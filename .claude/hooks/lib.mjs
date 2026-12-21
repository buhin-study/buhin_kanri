// Hooks 共通処理：標準入力の JSON 読み込み、パスの正規化、ブロック
import path from 'node:path';

export async function readInput() {
  let raw = '';
  for await (const chunk of process.stdin) raw += chunk;
  try {
    return JSON.parse(raw || '{}');
  } catch {
    return {};
  }
}

export function projectDir(input) {
  return process.env.CLAUDE_PROJECT_DIR || input.cwd || process.cwd();
}

// リポジトリのルートからの相対パス（区切りは / ）。リポジトリの外なら null
export function relPath(input, file) {
  if (!file) return null;
  const root = projectDir(input);
  const win = /^[A-Za-z]:[\\/]/.test(root) || /^[A-Za-z]:[\\/]/.test(file) || root.includes('\\');
  const p = win ? path.win32 : path.posix;
  const abs = p.isAbsolute(file) ? file : p.join(root, file);
  const rel = p.relative(root, abs);
  if (!rel || rel.startsWith('..') || p.isAbsolute(rel)) return null;
  return rel.split(p.sep).join('/');
}

// exit 2 で止める。理由は Claude に伝わる
export function block(reason) {
  process.stderr.write(reason + '\n');
  process.exit(2);
}
