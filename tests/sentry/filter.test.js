import assert from "node:assert/strict";
import { test } from "node:test";
import { createEventFilter, removeQuery } from "../../composeApp/sentry/filter.js";

const ORIGIN = "https://neup.test";

test("주소의 쿼리와 해시를 지운다", () => {
    assert.equal(removeQuery("https://neup.test/login?token=1#a"), "https://neup.test/login");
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

    assert.ok(filter(eventOf("A", "1")));
    assert.equal(filter(eventOf("A", "1")), null);
});

test("한 번 열 때 다섯 건까지만 보낸다", () => {
    const filter = filterOf();
    for (let i = 1; i <= 5; i++) assert.ok(filter(eventOf("A", `${i}`)));

    assert.equal(filter(eventOf("A", "6")), null);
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

    const sent = filterOf()(event);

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