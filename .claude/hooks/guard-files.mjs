// PreToolUse（Edit / Write / MultiEdit / NotebookEdit）
// 変更してはいけないファイルへの書き込みを止める（CLAUDE.md「4. 守ること」）
import fs from 'node:fs';
import path from 'node:path';
import { readInput, relPath, projectDir, block } from './lib.mjs';

const input = await readInput();
const tool = input.tool_name || '';
const ti = input.tool_input || {};
const file = ti.file_path || ti.notebook_path || '';
const rel = relPath(input, file);

if (!rel) {
  // リポジトリの外（Claude Code 自身の計画ファイルなど）は止めない。ただし DB ファイルは止める
  if (/\.(db|sqlite|sqlite3)$/i.test(file)) block(`【Hook】DB ファイル（${file}）は変更できません（CLAUDE.md 4-2）。`);
  process.exit(0);
}

const lower = rel.toLowerCase();

// 1. 旧システムは読むだけ
if (lower.startsWith('legacy/')) {
  block(`【Hook】legacy/ は参照のみです。${rel} は変更できません（CLAUDE.md 4-1）。新システムの作業は new/ の中で行ってください。`);
}

// 2. DB・初期データ
if (/\.(db|sqlite|sqlite3)$/.test(lower) || /(^|\/)db\/(schema|seed)\.sql$/.test(lower)) {
  block(`【Hook】DB と初期データ（${rel}）は変更できません（CLAUDE.md 4-2）。`);
}

// 3. 設定ファイル（人が変更する）
if (lower === '.mcp.json' || lower === '.claude/settings.json' || lower.startsWith('.claude/hooks/')) {
  block(`【Hook】${rel} は人が変更するファイルです。変更が必要なら、内容を提案して人に依頼してください（CLAUDE.md 7）。`);
}

// 4. legacy からコピーした業務処理：新規作成（コピー）だけ許可し、変更は止める
const copied = /^new\/src\/main\/java\/jp\/example\/buhin\/(service|dao|model)\//.test(rel)
  || /^new\/src\/main\/java\/jp\/example\/buhin\/common\/(dbutil|codename)\.java$/.test(lower);
if (copied) {
  const abs = path.isAbsolute(file) ? file : path.join(projectDir(input), file);
  const exists = fs.existsSync(abs);
  if (tool === 'Write' && !exists) {
    process.exit(0); // legacy からのコピー（新規作成）は可
  }
  block(`【Hook】${rel} は legacy からコピーした業務処理です。中身は変更できません（CLAUDE.md 3-1・4-2）。`);
}

process.exit(0);
