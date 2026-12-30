// Run from the repository root with Node.js 18+ and JDK 17+ on PATH.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const { execFileSync } = require('node:child_process');
const root = path.resolve(__dirname, '..');
const page = fs.readFileSync(path.join(root, 'index.html'), 'utf8');
const source = page.match(/<script id="engine">([\s\S]*?)<\/script>/)[1];
const lens = vm.runInNewContext(source + '\nSortLens');
assert.deepEqual([...lens.parse('3, -5，+4 0')], [3, -5, 4, 0]);
assert.deepEqual([...lens.parse('[]')], []);
for (const s of ['', '1,,3', '1.2', '100', '1 2 3 4 5 6 7 8 9 10 11']) {
  assert.throws(() => lens.parse(s));
}
const failures = {correct:0, bound:0, once:0, flag:0};
const examples = {bound:[1,0], once:[1,1,0], flag:[1,1,0,1]};
for (const [mode, input] of Object.entries(examples)) {
  const {first, count} = lens.suite(mode);
  assert.equal(count, 121);
  assert.deepEqual([...first], input);
}
assert.equal(lens.suite('correct').passed, 121);
const dir = fs.mkdtempSync(path.join(require('node:os').tmpdir(), 'sortlens-'));
const run = (file, args) => execFileSync(file, args, {
  cwd:root, encoding:'utf8', maxBuffer:8*1024*1024, windowsHide:true
});
try {
  run('javac', ['--release','17','-encoding','UTF-8','-d',dir,
    'java/SortLens.java','java/SortLensTest.java','tests/EmitCases.java']);
  process.stdout.write(run('java',['-cp',dir,'SortLensTest']));
  const lines=run('java',['-cp',dir,'EmitCases']).trim().split(/\r?\n/);
  assert.equal(lines.length,9841);
  for (const line of lines) {
    const [input, results] = JSON.parse(line);
    const sorted=input.slice().sort((x,y)=>x-y);
    for(const mode of lens.modes) {
      const frames=lens.trace(Object.freeze(input),mode);
      const output=frames.at(-1).values;
      assert.deepEqual(output,results[mode]);
      assert.deepEqual(output.slice().sort((x,y)=>x-y),sorted);
      if(!lens.ordered(output)) failures[mode]++;
      for (let k=1; k<frames.length; k++) {
        const a=frames[k-1], b=frames[k];
        const expected=a.values.slice();
        assert.equal(b.comparisons-a.comparisons,Number(b.left>=0));
        assert.equal(b.swaps-a.swaps,Number(b.kind==='swap'));
        if(b.left>=0) {
          const j=b.left;
          assert.equal(b.pair[0],expected[j]);
          assert.equal(b.pair[1],expected[j+1]);
          if(expected[j]>expected[j+1]) [expected[j],expected[j+1]]=[expected[j+1],expected[j]];
        }
        assert.deepEqual(b.values,expected);
      }
    }
  }
  assert.deepEqual(failures,{correct:0,bound:6297,once:8920,flag:3678});
  console.log('OK: 39,364 Java and JS outputs agree. All trace transitions checked.');
} finally {
  for(const name of ['SortLens.class','SortLensTest.class','EmitCases.class']) {
    const file=path.join(dir,name);
    if(fs.existsSync(file)) fs.unlinkSync(file);
  }
  fs.rmdirSync(dir);
}
