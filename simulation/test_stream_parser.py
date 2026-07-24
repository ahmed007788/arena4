#!/usr/bin/env python3
"""
Simulation test for the Arena.ai stream parser.
Tests the SSE-like streaming format that arena.ai uses.
"""

import json
import sys
from typing import Optional

# Simulated StreamEvent types (mirrors Kotlin sealed class)
class StreamEvent:
    class Text:
        def __init__(self, content: str):
            self.content = content
        def __repr__(self): return f"Text({self.content[:30]})"

    class Reasoning:
        def __init__(self, content: str):
            self.content = content
        def __repr__(self): return f"Reasoning({self.content[:30]})"

    class Citation:
        def __init__(self, data: dict):
            self.data = data
        def __repr__(self): return f"Citation({list(self.data.keys())})"

    class Image:
        def __init__(self, urls: list):
            self.urls = urls
        def __repr__(self): return f"Image({len(self.urls)} urls)"

    class Metadata:
        def __init__(self, data: dict):
            self.data = data
        def __repr__(self): return f"Metadata({self.data.get('finishReason', '?')})"

    class Error:
        def __init__(self, message: str):
            self.message = message
        def __repr__(self): return f"Error({self.message})"

    class Done:
        def __repr__(self): return "Done"

    class StandardSSE:
        def __init__(self, data: dict):
            self.data = data
        def __repr__(self): return f"StandardSSE({list(self.data.keys())})"


class StreamParser:
    """Python version of the Kotlin StreamParser for testing"""
    
    def parse_line(self, line: str) -> Optional[object]:
        if not line or not line.strip():
            return None
        
        data = line.strip()
        if data.startswith("data:"):
            data = data[5:].strip()
        
        if data == "[DONE]":
            return StreamEvent.Done()
        if data.startswith(":"):
            return None  # keepalive
        
        if data.startswith("ag:"):
            content = data[3:]
            try:
                content = json.loads(content)
            except:
                pass
            return StreamEvent.Reasoning(content)
        
        elif data.startswith("a0:"):
            content = data[3:]
            try:
                content = json.loads(content)
            except:
                pass
            return StreamEvent.Text(content)
        
        elif data.startswith("ac:"):
            try:
                d = json.loads(data[3:])
                return StreamEvent.Citation(d)
            except:
                return None
        
        elif data.startswith("a2:"):
            try:
                items = json.loads(data[3:])
                urls = [item["image"] for item in items if isinstance(item, dict) and "image" in item]
                return StreamEvent.Image(urls)
            except:
                return None
        
        elif data.startswith("ad:"):
            try:
                d = json.loads(data[3:])
                return StreamEvent.Metadata(d)
            except:
                return None
        
        elif data.startswith("a3:"):
            content = data[3:]
            try:
                content = json.loads(content)
            except:
                pass
            return StreamEvent.Error(content)
        
        elif data.startswith("{"):
            try:
                d = json.loads(data)
                return StreamEvent.StandardSSE(d)
            except:
                return None
        
        return None


def test_stream_parsing():
    """Test the stream parser with realistic data"""
    parser = StreamParser()
    tests_passed = 0
    tests_failed = 0

    # Test 1: Basic text chunk
    result = parser.parse_line('a0:"Hello, "')
    assert isinstance(result, StreamEvent.Text), "Test 1 failed"
    assert result.content == "Hello, ", "Test 1 content failed"
    tests_passed += 1
    print("✅ Test 1: Basic text chunk")

    # Test 2: Text with JSON special chars
    result = parser.parse_line('a0:"Hello\\nWorld\\tTest"')
    assert isinstance(result, StreamEvent.Text), "Test 2 failed"
    tests_passed += 1
    print("✅ Test 2: Text with special chars")

    # Test 3: Reasoning content
    result = parser.parse_line('ag:"Let me think about this..."')
    assert isinstance(result, StreamEvent.Reasoning), "Test 3 failed"
    assert "think" in result.content, "Test 3 content failed"
    tests_passed += 1
    print("✅ Test 3: Reasoning content")

    # Test 4: Citation
    result = parser.parse_line('ac:{"toolCallId":"call_123","argsTextDelta":"{\\"source\\":{\\"title\\":\\"Test\\"}}"}')
    assert isinstance(result, StreamEvent.Citation), "Test 4 failed"
    tests_passed += 1
    print("✅ Test 4: Citation")

    # Test 5: Image generation
    result = parser.parse_line('a2:[{"type":"image","image":"https://arena.ai/generated.png"}]')
    assert isinstance(result, StreamEvent.Image), "Test 5 failed"
    assert len(result.urls) == 1, "Test 5 url count failed"
    tests_passed += 1
    print("✅ Test 5: Image generation")

    # Test 6: Metadata (finish)
    result = parser.parse_line('ad:{"finishReason":"stop"}')
    assert isinstance(result, StreamEvent.Metadata), "Test 6 failed"
    assert result.data["finishReason"] == "stop", "Test 6 reason failed"
    tests_passed += 1
    print("✅ Test 6: Metadata finish")

    # Test 7: Error
    result = parser.parse_line('a3:"An error occurred"')
    assert isinstance(result, StreamEvent.Error), "Test 7 failed"
    assert "error" in result.message.lower(), "Test 7 message failed"
    tests_passed += 1
    print("✅ Test 7: Error message")

    # Test 8: Standard SSE
    result = parser.parse_line('{"choices":[{"delta":{"content":"Hello"}}]}')
    assert isinstance(result, StreamEvent.StandardSSE), "Test 8 failed"
    assert "choices" in result.data, "Test 8 data failed"
    tests_passed += 1
    print("✅ Test 8: Standard SSE JSON")

    # Test 9: Done
    result = parser.parse_line("data: [DONE]")
    assert isinstance(result, StreamEvent.Done), "Test 9 failed"
    tests_passed += 1
    print("✅ Test 9: Done signal")

    # Test 10: Keep-alive
    result = parser.parse_line(": keep-alive")
    assert result is None, "Test 10 failed (keepalive should return None)"
    tests_passed += 1
    print("✅ Test 10: Keep-alive comment")

    # Test 11: Full conversation simulation
    print("\n--- Test 11: Full conversation simulation ---")
    stream_lines = [
        ': keep-alive',
        'ag:"Let me analyze your request."',
        'a0:"I understand you want to know about AI models."',
        'a0:" Currently, the top model is "',
        'a0:"Claude Opus 4.6."',
        'ac:{"toolCallId":"search_1","argsTextDelta":"{\\"source\\":{\\"title\\":\\"Arena Leaderboard\\",\\"url\\":\\"https://arena.ai/leaderboard\\"}}"}',
        'ad:{"finishReason":"stop"}',
        'data: [DONE]',
    ]
    
    events = []
    for line in stream_lines:
        event = parser.parse_line(line)
        if event:
            events.append(event)
    
    assert len(events) == 7, f"Expected 7 events, got {len(events)}"
    reasoning_events = [e for e in events if isinstance(e, StreamEvent.Reasoning)]
    text_events = [e for e in events if isinstance(e, StreamEvent.Text)]
    citation_events = [e for e in events if isinstance(e, StreamEvent.Citation)]
    metadata_events = [e for e in events if isinstance(e, StreamEvent.Metadata)]
    done_events = [e for e in events if isinstance(e, StreamEvent.Done)]
    
    assert len(reasoning_events) == 1, f"Expected 1 reasoning, got {len(reasoning_events)}"
    assert len(text_events) == 3, f"Expected 3 text chunks, got {len(text_events)}"
    assert len(citation_events) == 1, f"Expected 1 citation, got {len(citation_events)}"
    assert len(metadata_events) == 1, f"Expected 1 metadata, got {len(metadata_events)}"
    assert len(done_events) == 1, f"Expected 1 done, got {len(done_events)}"
    
    full_text = "".join(e.content for e in text_events)
    assert "Claude Opus 4.6" in full_text, "Full text should contain model name"
    
    tests_passed += 1
    print("✅ Test 11: Full conversation simulation")
    print(f"   Events: Reasoning={len(reasoning_events)}, Text={len(text_events)}, Citations={len(citation_events)}")
    print(f"   Full text: {full_text}")

    print(f"\n{'='*50}")
    print(f"Results: {tests_passed} passed, {tests_failed} failed")
    print(f"{'='*50}")
    
    return tests_failed == 0


def test_api_models():
    """Test model data structure matches arena.ai format"""
    print("\n--- Test: Model data structure ---")
    
    # Simulate what we extract from arena.ai HTML
    models_json = """
    [
        {
            "id": "claude-opus-4-6",
            "publicName": "Claude Opus 4.6",
            "organization": "Anthropic",
            "rank": 1,
            "capabilities": {
                "inputCapabilities": {"text": true, "image": true},
                "outputCapabilities": {"text": true, "code": true, "reasoning": true}
            },
            "eloScore": 1502.0,
            "confidenceInterval": [5.2, 4.8]
        },
        {
            "id": "gemini-3-pro",
            "publicName": "Gemini 3 Pro",
            "organization": "Google",
            "rank": 4,
            "capabilities": {
                "inputCapabilities": {"text": true, "image": true},
                "outputCapabilities": {"text": true, "code": true, "search": true}
            },
            "eloScore": 1487.0,
            "confidenceInterval": [6.1, 5.9]
        }
    ]
    """
    
    models = json.loads(models_json)
    assert len(models) == 2, "Should have 2 models"
    
    # Test model 1
    m1 = models[0]
    assert m1["id"] == "claude-opus-4-6"
    assert m1["capabilities"]["outputCapabilities"]["text"] == True
    assert m1["capabilities"]["outputCapabilities"]["code"] == True
    
    # Test model 2
    m2 = models[1]
    assert m2["publicName"] == "Gemini 3 Pro"
    assert m2["capabilities"]["outputCapabilities"]["search"] == True
    
    # Filter test
    text_models = [m for m in models if m["capabilities"]["outputCapabilities"].get("text")]
    assert len(text_models) == 2
    
    image_models = [m for m in models if m["capabilities"]["outputCapabilities"].get("image")]
    assert len(image_models) == 0  # Neither has image output
    
    print(f"✅ Model structure test passed ({len(models)} models)")
    for m in models:
        caps = m["capabilities"]["outputCapabilities"]
        print(f"   {m['publicName']} ({m['organization']}): text={caps.get('text')}, code={caps.get('code')}, search={caps.get('search')}")
    
    return True


def test_conversation_flow():
    """Test the complete conversation flow"""
    print("\n--- Test: Complete conversation flow ---")
    
    # Simulate creating a conversation
    import hashlib
    import uuid
    
    session_id = str(uuid.uuid4())
    user_msg_id = str(uuid.uuid4())
    model_msg_id = str(uuid.uuid4())
    model_b_msg_id = str(uuid.uuid4())
    
    # Build the request payload (same format as arena.ai expects)
    payload = {
        "id": session_id,
        "mode": "direct",
        "modelAId": "claude-opus-4-6",
        "userMessageId": user_msg_id,
        "modelAMessageId": model_msg_id,
        "modelBMessageId": model_b_msg_id,
        "userMessage": {
            "content": "What are the best AI models?",
            "experimental_attachments": None,
            "metadata": {}
        },
        "modality": "chat",
        "recaptchaV3Token": ""
    }
    
    # Validate payload structure
    assert "id" in payload
    assert "mode" in payload
    assert "modelAId" in payload
    assert "userMessage" in payload
    assert "content" in payload["userMessage"]
    
    # Test conversation ID generation (matching what we do in Kotlin)
    conversation_key = f"test_key_claude-opus-4-6_What are the best AI models?"
    conversation_id = hashlib.sha256(conversation_key.encode()).hexdigest()[:16]
    assert len(conversation_id) == 16, f"Expected 16 char ID, got {len(conversation_id)}"
    
    print(f"✅ Conversation flow test passed")
    print(f"   Session ID: {session_id[:8]}...")
    print(f"   Conversation ID: {conversation_id}")
    print(f"   Payload model: {payload['modelAId']}")
    print(f"   Payload content: {payload['userMessage']['content'][:50]}...")
    
    return True


def test_error_handling():
    """Test error handling scenarios"""
    print("\n--- Test: Error handling ---")
    parser = StreamParser()
    
    # Test 1: Empty input
    result = parser.parse_line("")
    assert result is None, "Empty input should return None"
    print("✅ Empty input handled")
    
    # Test 2: Whitespace only
    result = parser.parse_line("   ")
    assert result is None, "Whitespace should return None"
    print("✅ Whitespace handled")
    
    # Test 3: Unknown prefix
    result = parser.parse_line("xx: some data")
    assert result is None, "Unknown prefix should return None"
    print("✅ Unknown prefix handled")
    
    # Test 4: Malformed JSON in a0:
    result = parser.parse_line("a0: {invalid}")
    assert isinstance(result, StreamEvent.Text), "Malformed JSON should fall through to raw text"
    print("✅ Malformed JSON fallback handled")
    
    # Test 5: Error states from API
    error_scenarios = [
        '{"error": {"message": "Rate limit exceeded", "code": 429}}',
        '{"error": {"message": "Model not found", "code": 404}}',
        '{"error": {"message": "Unauthorized", "code": 401}}',
    ]
    for error_json in error_scenarios:
        result = parser.parse_line(error_json)
        assert isinstance(result, StreamEvent.StandardSSE), f"Failed for {error_json[:50]}"
    print(f"✅ {len(error_scenarios)} error scenarios handled")
    
    return True


def main():
    print("=" * 50)
    print("Arena4 - Simulation Tests")
    print("=" * 50)
    
    all_passed = True
    
    try:
        all_passed &= test_stream_parsing()
    except AssertionError as e:
        print(f"❌ Stream parsing test failed: {e}")
        all_passed = False
    
    try:
        all_passed &= test_api_models()
    except AssertionError as e:
        print(f"❌ API models test failed: {e}")
        all_passed = False
    
    try:
        all_passed &= test_conversation_flow()
    except AssertionError as e:
        print(f"❌ Conversation flow test failed: {e}")
        all_passed = False
    
    try:
        all_passed &= test_error_handling()
    except AssertionError as e:
        print(f"❌ Error handling test failed: {e}")
        all_passed = False
    
    print(f"\n{'='*50}")
    if all_passed:
        print("✅ ALL TESTS PASSED")
    else:
        print("❌ SOME TESTS FAILED")
    print(f"{'='*50}")
    
    return 0 if all_passed else 1


if __name__ == "__main__":
    sys.exit(main())
