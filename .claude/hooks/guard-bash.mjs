// PreToolUse（Bash）
// 1. 禁止コマンドを止める（CLAUDE.md「6. Git のルール」「7. してはいけないこと」）
// 2. git commit の前に、トークンの混入と TypeScript の型エラーを確認する（コミット前テスト）
import { execSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { readInput, projectDir, block } from './lib.mjs';

const input = await readInput();
const cmd = String((input.tool_input || {}).command || '');
const root = projectDir(input);

const rules = [
  [/git\s+push\b[^\n;&|]*(\s--force\b|\s-f\b|\s--force-with-lease\b|\s\+\S)/, 'git push --force は使えません（CLAUDE.md 6）。'],
  [/git\s+push\b[^\n;&|]*\s(origin\s+)?(main|HEAD:main)(\s|$)/, 'main に直接 push できません。ブランチを作って PR を出してください（CLAUDE.md 6）。'],
  [/git\s+branch\b[^\n;&|]*\s-D\b/, 'git branch -D は使えません。マージ済みのブランチは -d で削除してください（CLAUDE.md 6）。'],
  [/git\s+reset\b[^\n;&|]*--hard/, 'git reset --hard は使えません（CLAUDE.md 6）。'],
  [/\brm\s+(-[a-zA-Z]*r[a-zA-Z]*f|-[a-zA-Z]*f[a-zA-Z]*r)\b/, 'rm -rf は使えません。'],
  [/(jetty:run|spring-boot:run)/, 'サーバーの起動は終わらないコマンドです。人がターミナルで起動します（CLAUDE.md 7）。'],
  [/(rm|del|mv|cp|copy|move|>)\s[^\n;&|]*app\.db/i, 'app.db を変更・削除するコマンドは使えません（CLAUDE.md 4-2）。'],
  [/(>>?|\btee\b(\s+-a)?)\s*["']?(\.\/)?legacy[\/\\]|\b(sed\s+-i|perl\s+-[a-z]*i)\b[^\n;&|]*legacy[\/\\]/i, 'legacy/ のファイルは変更できません（CLAUDE.md 4-1）。'],
];
// legacy/ を書き換えるファイル操作（cp・copy は「コピー先」が legacy/ のときだけ止める。legacy からのコピーは可）
const isLegacy = (t) => /^(\.\/)?legacy([\/\\]|$)/i.test(t);
for (const seg of cmd.split(/&&|\|\||;|\||\n/)) {
  const toks = seg.trim().split(/\s+/).map((t) => t.replace(/^["']|["']$/g, '')).filter(Boolean);
  if (!toks.length) continue;
  const name = toks[0].toLowerCase();
  const args = toks.slice(1).filter((t) => !t.startsWith('-'));
  if (['rm', 'del', 'erase', 'mv', 'move', 'ren', 'rename', 'touch', 'truncate', 'rmdir'].includes(name) && args.some(isLegacy)) {
    block(`【Hook】legacy/ のファイルは変更・移動・削除できません（CLAUDE.md 4-1）。\n実行しようとしたコマンド：${cmd}`);
  }
  // cp・copy・xcopy は最後の引数、robocopy は2番目の引数（robocopy <コピー元> <コピー先> [ファイル]）がコピー先
  const dest = name === 'robocopy' ? args[1] : args[args.length - 1];
  if (['cp', 'copy', 'xcopy', 'robocopy'].includes(name) && args.length >= 2 && dest && isLegacy(dest)) {
    block(`【Hook】legacy/ へはコピーできません（CLAUDE.md 4-1）。legacy からのコピーは可能です。\n実行しようとしたコマンド：${cmd}`);
  }
}

for (const [re, msg] of rules) {
  if (re.test(cmd)) block(`【Hook】${msg}\n実行しようとしたコマンド：${cmd}`);
}

// ---- コミット前のチェック ----
if (/git\s+commit\b/.test(cmd)) {
  const run = (c, cwd = root) => execSync(c, { cwd, encoding: 'utf8', stdio: ['ignore', 'pipe', 'pipe'], shell: true });

  // (a) トークン・パスワードの混入
  let diff = '';
  try {
    diff = run('git diff --cached -U0');
  } catch {
    diff = '';
  }
  const added = diff.split('\n').filter((l) => l.startsWith('+') && !l.startsWith('+++')).join('\n');
  const secret = /(github_pat_[A-Za-z0-9_]{20,}|gh[pousr]_[A-Za-z0-9]{30,}|-----BEGIN [A-Z ]*PRIVATE KEY-----|(password|passwd|secret)\s*[:=]\s*["'][^"'\s]{6,})/i;
  if (secret.test(added)) {
    block('【Hook】コミットしようとしている変更に、トークンまたはパスワードらしい文字列があります。コミットを中止しました。該当箇所を消してから、もう一度ステージしてください（リポジトリは Public です）。');
  }

  // (b) legacy/ の変更が含まれていないか
  let names = '';
  try {
    names = run('git diff --cached --name-only');
  } catch {
    names = '';
  }
  if (names.split('\n').some((n) => n.startsWith('legacy/'))) {
    block('【Hook】ステージに legacy/ の変更が含まれています。legacy/ は変更できません。git restore --staged legacy/ で外してください。');
  }

  // (c) TypeScript の型チェック（new/ に tsconfig.json がある場合だけ）
  const newDir = path.join(root, 'new');
  if (fs.existsSync(path.join(newDir, 'tsconfig.json'))) {
    try {
      run('npx --no-install tsc --noEmit -p .', newDir);
    } catch (e) {
      const out = `${e.stdout || ''}${e.stderr || ''}`.trim().split('\n').slice(0, 30).join('\n');
      block(`【Hook】TypeScript の型チェックでエラーが出たため、コミットを中止しました。直してからコミットしてください。\n${out}`);
    }
  }
}

process.exit(0);
