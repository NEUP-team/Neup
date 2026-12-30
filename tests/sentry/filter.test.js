import assert from "node:assert/strict";
import { test } from "node:test";
import { createEventFilter, removeQuery } from "../../composeApp/sentry/filter.js";

const ORIGIN = "https://neup.test";

test("주소의 쿼리와 해시를 지운다", () => {
    assert.equal(removeQuery("https://neup.test/login?token=1#a"), "https://neup.test/login");
});

test("원래 원인이 없으면 오류를 하나만 남긴다", () => {
    const event = filterOf()(eventOf("RuntimeException", "바깥 오류"), hintOf(""));

    assert.deepEqual(typesOf(event), ["RuntimeException"]);
});

test("원래 원인의 이름과 문구를 앞에 남긴다", () => {
    const stack = [
        "RuntimeException: Exception while trying to handle coroutine exception",
        "    at js_code (composeApp.js:1:1)",
        "Caused by: com.neup.SomeException: 불러오지 못함",
        "    at js_code (composeApp.js:1:1)"
    ].join("\n");

    const event = filterOf()(eventOf("RuntimeException", "바깥 오류"), hintOf(stack));

    assert.deepEqual(event.exception.values[0], { type: "SomeException", value: "불러오지 못함" });
    assert.deepEqual(typesOf(event), ["SomeException", "RuntimeException"]);
});

test("원인이 여러 겹이면 가장 안쪽 원인을 남긴다", () => {
    const stack = "A: 1\nCaused by: x.B: 2\nCaused by: x.C: 3";

    const event = filterOf()(eventOf("A", "1"), hintOf(stack));

    assert.deepEqual(typesOf(event), ["C", "A"]);
});

test("문구가 없는 원인은 이름만 남긴다", () => {
    const event = filterOf()(eventOf("A", "1"), hintOf("A: 1\nCaused by: x.B"));

    assert.deepEqual(event.exception.values[0], { type: "B", value: "" });
});

test("함께 막힌 다른 오류의 원인은 남기지 않는다", () => {
    const stack = "A: 1\n    Suppressed: x.B: 2\n    Caused by: x.C: 3";

    const event = filterOf()(eventOf("A", "1"), hintOf(stack));

    assert.deepEqual(typesOf(event), ["A"]);
});

test("원인 문구에서도 주소의 쿼리를 지운다", () => {
    const stack = "A: 1\nCaused by: x.B: 실패 https://neup.test/a?token=secret";

    const event = filterOf()(eventOf("A", "1"), hintOf(stack));

    assert.equal(event.exception.values[0].value, "실패 https://neup.test/a");
});

test("원인 문구에서도 응답 내용을 지우고 위치만 남긴다", () => {
    const stack = "A: 1\nCaused by: x.JsonDecodingException: 오류 at path: $.nickname 내용: 비밀";

    const event = filterOf()(eventOf("A", "1"), hintOf(stack));

    assert.equal(event.exception.values[0].value, "at path: $.nickname");
});

test("오류가 Error가 아니어도 보낸다", () => {
    for (const hint of [undefined, {}, { originalException: null }, { originalException: "글자" }]) {
        const event = filterOf()(eventOf("Error", "오류"), hint);

        assert.deepEqual(typesOf(event), ["Error"]);
    }
});

test("원인이 다른 오류는 따로 보낸다", () => {
    const filter = filterOf();

    assert.ok(filter(eventOf("A", "1"), hintOf("A: 1\nCaused by: x.B: 2")));
    assert.ok(filter(eventOf("A", "1"), hintOf("A: 1\nCaused by: x.C: 3")));
});

test("응답 오류는 내용을 지우고 위치만 남긴다", () => {
    const value = "오류 at path: $.nickname 내용: 비밀";

    const event = filterOf()(eventOf("JsonDecodingException", value));

    assert.equal(event.exception.values[0].value, "at path: $.nickname");
});

test("문구는 첫 줄의 200자까지만 남긴다", () => {
    const event = filterOf()(eventOf("A", `${"가".repeat(201)}\n비밀`));

    assert.equal(event.exception.values[0].value, "가".repeat(200));
});

test("같은 오류는 한 번만 보낸다", () => {
    const filter = filterOf();

    assert.ok(filter(eventOf("A", "1"), {}));
    assert.equal(filter(eventOf("A", "1"), {}), null);
});

test("한 번 열 때 다섯 건까지만 보낸다", () => {
    const filter = filterOf();
    for (let i = 1; i <= 5; i++) assert.ok(filter(eventOf("A", `${i}`), {}));

    assert.equal(filter(eventOf("A", "6"), {}), null);
});

test("늪의 파일이 아닌 줄과 추가 정보를 지운다", () => {
    const event = eventOf("A", "1");
    event.extra = { secret: 1 };
    event.exception.values[0].stacktrace = {
        frames: [
            { filename: `${ORIGIN}/composeApp.js`, function: "app" },
            { filename: `${ORIGIN}/post/1`, function: "page" },
            { filename: "https://other.test/a.js", function: "other" }
        ]
    };

    const sent = filterOf()(event, {});

    const { frames } = sent.exception.values[0].stacktrace;
    assert.deepEqual(frames.map((frame) => frame.function), ["app"]);
    assert.equal(sent.extra, undefined);
    assert.deepEqual(sent.request, { url: `${ORIGIN}/feed`, headers: { "User-Agent": "test" } });
});

function filterOf() {
    return createEventFilter({ origin: ORIGIN, userAgent: "test" });
}

function eventOf(type, value) {
    return { exception: { values: [{ type, value }] }, request: { url: `${ORIGIN}/feed?token=1` } };
}

function hintOf(stack) {
    return { originalException: { stack } };
}

function typesOf(event) {
    return event.exception.values.map(({ type }) => type);
}