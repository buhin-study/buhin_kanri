// PostToolUse（Edit / Write / MultiEdit）
// new/ の .ts・.java を保存した後に、
// 1. 整形（new/ に prettier が入っている場合だけ）
// 2. 根拠コメント「// 根拠:」があるか確認（CLAUDE.md 4-4）
// 問題があれば exit 2 で Claude に伝える（変更は取り消されない。Claude が直す）
import { execSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { readInput, relPath, projectDir, block } from './lib.mjs';

const input = await readInput();
const ti = input.tool_input || {};
const file = ti.file_path || '';
const rel = relPath(input, file);
if (!rel || !rel.startsWith('new/') || !/\.(ts|java)$/.test(rel)) process.exit(0);

const root = projectDir(input);
const abs = path.isAbsolute(file) ? file : path.join(root, file);
if (!fs.existsSync(abs)) process.exit(0);

// 1. 整形（prettier が new/ に入っているときだけ。なければ何もしない）
const newDir = path.join(root, 'new');
const prettierBin = path.join(newDir, 'node_modules', '.bin', process.platform === 'win32' ? 'prettier.cmd' : 'prettier');
if (rel.endsWith('.ts') && fs.existsSync(prettierBin)) {
  try {
    execSync(`npx --no-install prettier --write "${abs}"`, { cwd: newDir, stdio: 'ignore', shell: true });
  } catch {
    // 整形の失敗では止めない
  }
}

// 2. 根拠コメントの確認
//    legacy からコピーした業務処理（service・dao・model・common）は対象外
if (/^new\/src\/main\/java\/jp\/example\/buhin\/(service|dao|model|common)\//.test(rel)) process.exit(0);

const text = fs.readFileSync(abs, 'utf8');
const codeLines = text
  .split(/\r?\n/)
  .map((l) => l.trim())
  .filter((l) => l && !l.startsWith('//') && !l.startsWith('*') && !l.startsWith('/*') && !l.startsWith('import ') && !l.startsWith('package ') && !/^[{}()\[\];,]+$/.test(l));
const basisCount = (text.match(/\/\/\s*根拠\s*:/g) || []).length;

if (codeLines.length >= 5 && basisCount === 0) {
  block(`【Hook】${rel} に根拠コメント（// 根拠: legacy/…:行番号）が1つもありません。新しく書いた処理ごとに、根拠となる旧コードの場所を書き足してください（CLAUDE.md 4-4）。旧コードに根拠のない処理なら、削除してください。`);
}

process.exit(0);
