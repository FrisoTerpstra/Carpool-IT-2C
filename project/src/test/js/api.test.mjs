import test from "node:test";
import assert from "node:assert/strict";
import { readFile } from "node:fs/promises";

// Import the browser ES module without needing npm or changing the project's module type.
const source = await readFile(new URL("../../main/resources/static/js/api.js", import.meta.url), "utf8");
const { apiRequest, signOut } = await import("data:text/javascript;base64," + Buffer.from(source).toString("base64"));

test("GET returns API 401 to the caller without redirecting", async () =>
{
    globalThis.fetch = async (path, options) =>
    {
        assert.equal(path, "/api/me");
        assert.equal(options.credentials, "same-origin");
        return new Response(null, { status: 401 });
    };
    const response = await apiRequest("/api/me");
    assert.equal(response.status, 401);
});

test("POST refreshes CSRF and sends its cookie value as a header", async () =>
{
    globalThis.document = { cookie: "XSRF-TOKEN=fresh-token" };
    const calls = [];
    globalThis.fetch = async (path, options) =>
    {
        calls.push(path);
        if (path === "/api/csrf")
        {
            return new Response(null, { status: 200 });
        }
        assert.equal(options.headers.get("X-XSRF-TOKEN"), "fresh-token");
        assert.equal(options.headers.get("Content-Type"), "application/json");
        return new Response(null, { status: 204 });
    };
    const response = await apiRequest("/api/trips",
        { method: "POST", headers: { "Content-Type": "application/json" }, body: "{}" });
    assert.equal(response.status, 204);
    assert.deepEqual(calls, ["/api/csrf", "/api/trips"]);
});

test("external paths are rejected and no CSRF header is sent elsewhere", async () =>
{
    await assert.rejects(apiRequest("https://other.example.test/api/trips"), /local/);
});

test("logout submits a browser form with the masked token rather than the raw cookie", async () =>
{
    const fields = [];
    let submitted = false;
    const form = { append: input => fields.push(input), submit: () => { submitted = true; } };
    globalThis.document = {
        cookie: "XSRF-TOKEN=raw-cookie-token",
        createElement: tag => tag === "form" ? form : {},
        body: { append: element => assert.equal(element, form) }
    };
    globalThis.fetch = async path =>
    {
        assert.equal(path, "/api/csrf");
        return new Response(JSON.stringify({ token: "masked-form-token", parameterName: "_csrf" }));
    };
    await signOut();
    assert.equal(form.method, "POST");
    assert.equal(form.action, "/logout");
    assert.equal(fields[0].name, "_csrf");
    assert.equal(fields[0].value, "masked-form-token");
    assert.equal(submitted, true);
});
