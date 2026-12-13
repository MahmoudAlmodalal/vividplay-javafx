const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

function createPlayer() {
  const elements = new Map();
  const revoked = [];
  const document = {
    getElementById(id) {
      if (!elements.has(id)) {
        const handlers = new Map();
        const classNames = new Set();
        elements.set(id, {
          textContent: "",
          duration: 0,
          value: "0.8",
          classList: { add: cls => classNames.add(cls), remove: cls => classNames.delete(cls) },
          addEventListener: (name, callback) => handlers.set(name, callback),
          emit: name => handlers.get(name)?.(),
          load() {},
          pause() {},
          play: async () => {},
          removeAttribute(name) { delete this[name]; },
        });
      }
      return elements.get(id);
    },
    addEventListener() {},
  };
  const html = fs.readFileSync(path.join(__dirname, "../docs/index.html"), "utf8");
  const source = html.match(/<script>([\s\S]+?)<\/script>/)[1];
  const context = vm.createContext({
    document,
    URL: { createObjectURL: () => "blob:preview", revokeObjectURL: url => revoked.push(url) },
  });
  vm.runInContext(source, context);
  return { context, get: id => elements.get(id), revoked };
}

test("known extension works when the browser supplies no MIME type", () => {
  const { context, get } = createPlayer();
  vm.runInContext("loadFile({type: '', name: 'example.WAV'})", context);
  assert.equal(get("video").src, "blob:preview");
  assert.equal(get("status").textContent, "example.WAV");
  vm.runInContext("loadFile({type: 'text/plain', name: 'notes.txt'})", context);
  assert.match(get("status").textContent, /video or audio/);
});

test("decode error resets the picker, controls and timeline", () => {
  const { context, get, revoked } = createPlayer();
  vm.runInContext("loadFile({type: 'video/mp4', name: 'invalid.mp4'})", context);
  get("video").error = { code: 4 };
  get("video").emit("error");
  assert.equal(get("empty").hidden, false);
  assert.equal(get("play").disabled, true);
  assert.equal(get("seek").disabled, true);
  assert.equal(get("seek").max, 0);
  assert.equal(get("duration").textContent, "00:00");
  assert.deepEqual(revoked, ["blob:preview"]);
});

test("volume and mute controls keep their label synchronized", () => {
  const { get } = createPlayer();
  get("volume").value = "0";
  get("volume").emit("input");
  assert.equal(get("mute").textContent, "Unmute");
  get("mute").emit("click");
  assert.equal(get("mute").textContent, "Mute");
  assert.ok(get("video").volume > 0);
});
