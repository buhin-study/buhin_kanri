# buhin_kanri
自動車部品管理システム 移行練習

## 学习笔记：Skills・MCP・Hooks（第2阶段）

这个仓库里给 Claude Code 准备的 3 种功能，各自的作用和用法。
规则本身写在 `CLAUDE.md` 里，这里只做简单说明。

### 1. Skills（`.claude/skills/`）

**是什么**：把「某类工作的做法」写成说明书（`SKILL.md`）。Claude 判断要做这类工作时，就会读这份说明书，按里面的步骤做。

**这次做了 3 个**

| Skill | 什么时候用 | 做什么 |
|---|---|---|
| `legacy-code-analysis` | 「SC01 を解析して」 | 读旧代码（Servlet・form・JSP・Service・DAO），按 10 个方面整理成表，每一行都写依据（文件名:行号） |
| `ts-migration` | 「SC01 を TS 化して」 | 按解析表在 `new/` 里写 DTO・Resource・Controller・JSP・TypeScript，每处加 `// 根拠:` 注释 |
| `migration-test` | 「SC01 の新旧比較をして」 | 做新旧对比表，人来操作画面，Claude 汇总结果并建 PR（不合并） |

**怎么用**：在 Claude Code 里直接用日文说要做的事就行。用 `/skills` 能看到列表（显示「project」的就是这 3 个）。

**注意**：设计书只作参考，不写也不改。新旧两个系统用同一个 `app.db`，对比更新类操作前要先备份 `app.db`。

### 2. MCP（`.mcp.json`）

**是什么**：让 Claude Code 能使用外部工具的连接方式。Claude Code 是「客户端」，各个 MCP 服务器提供工具。

**这次连了 2 个**

| MCP | 在哪里运行 | 做什么 | 需要什么 |
|---|---|---|---|
| `github` | GitHub 的服务器（HTTPS） | 读 Issue、建 PR、写评论 | 令牌（环境变量 `GITHUB_PAT`），Resource owner 选 `buhin-study` |
| `sqlite` | 自己电脑上的进程（`node-sqlite-mcp`） | **只读**查看 `app.db`（表一览、表结构、SELECT） | Node.js |

**分工**：
- 写代码 → Claude 在本机改文件
- commit / push → Git（不是 MCP）
- 读 Issue・建 PR・写评论 → GitHub MCP
- 合并 → 人在浏览器里操作

**怎么用**：用 `/mcp` 确认 `github` 和 `sqlite` 都是 ✓。例：
- 「buhin-study/buhin_kanri の Issue #1 を読んで」
- 「sqlite MCP で C:\Users\<ユーザー名>\buhin-kanri\app.db の BUHIN テーブルの件数を見せて」

**注意**：画面上的操作（登录、出库）是系统自己的 Java（DAO）读写 DB，跟 MCP 没有关系。sqlite MCP 是在 SQLite 引擎层面只读的，改不了数据。令牌不要贴到聊天、截图或文件里。

### 3. Hooks（`.claude/settings.json`・`.claude/hooks/`）

**是什么**：在 Claude 执行操作的「之前」或「之后」自动运行的检查程序。规则写在 CLAUDE.md 里，Claude 也可能忘记，Hooks 用程序把它强制拦下。

**这次做了 3 个**

| Hook | 时机 | 检查内容 |
|---|---|---|
| `guard-files.mjs` | 改文件之前 | 拦下：改 `legacy/`、改 DB・schema・seed、改 `.mcp.json`・`settings.json`・Hooks 本身、修改从 legacy 复制来的 service・dao・model（第一次复制可以） |
| `guard-bash.mjs` | 执行命令之前 | 拦下：`push --force`、直接 push 到 main、`branch -D`、`reset --hard`、`rm -rf`、启动服务器、改删 `app.db`、写入 legacy（`>>`・`rm`・复制到 legacy 等）。**`git commit` 前**检查：有没有令牌・密码、有没有 legacy 的改动、TypeScript 类型错误 |
| `check-after-edit.mjs` | 改 `new/` 里的 .ts・.java 之后 | 有 prettier 时自动整形；一条 `// 根拠:` 注释都没有时提醒 Claude 补上 |

**原理**：Hook 收到要执行的操作内容（JSON），检查后用退出码 2 拦下，拦下的原因会传给 Claude，Claude 会自己改正做法。

**怎么用**：不用特别操作，自动生效。用 `/hooks` 能看到注册情况（3 hooks on 2 events）。

**注意**：
- `.mcp.json`・`.claude/settings.json`・Hooks 本身只能由人来改（Claude 改会被拦下）。
- Hooks 不是万能的。CLAUDE.md 的规则、manual mode 的确认、人的目视检查，再加上 Hooks，多层把关。
- 每次启动 Claude Code 后，确认最下面是「manual mode on」，不是 auto mode。
