// 跨平台模块构建入口，直接启动 Java Wrapper，不依赖 bat 或 shell。
import { spawn } from 'node:child_process';
import { fileURLToPath } from 'node:url';
import path from 'node:path';
import fs from 'node:fs';

const sdk = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const wrapper = path.join(sdk, 'dist', 'wrapper', 'gradle-wrapper.jar');
if (!fs.existsSync(wrapper)) throw new Error('SDK 尚未导出，请先取得包含 dist 的 SDK 发布包。');
const java = process.env.JAVA_HOME
    ? path.join(process.env.JAVA_HOME, 'bin', process.platform === 'win32' ? 'java.exe' : 'java')
    : 'java';
const args = process.argv.slice(2);
if (args.length === 0) throw new Error('请传入构建任务，例如 bundleReleaseVpm。当前目录应为模块仓库。');
const child = spawn(java, ['-Dfile.encoding=UTF-8', '-classpath', wrapper,
    'org.gradle.wrapper.GradleWrapperMain', ...args, `-PmoduleSdk=${sdk}`, '--no-daemon', '--max-workers=2'],
    { cwd: process.cwd(), stdio: 'inherit', windowsHide: true, shell: false });
child.on('error', error => { console.error(error.message); process.exitCode = 1; });
child.on('exit', code => { process.exitCode = code ?? 1; });
