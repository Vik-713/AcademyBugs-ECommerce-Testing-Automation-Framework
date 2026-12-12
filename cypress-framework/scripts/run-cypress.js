const { spawnSync } = require('child_process');
const path = require('path');

const cleanEnv = { ...process.env };
// Unset ELECTRON_RUN_AS_NODE when launched from Electron-based IDEs/terminals
delete cleanEnv.ELECTRON_RUN_AS_NODE;

const cypressCli = path.resolve(__dirname, '..', 'node_modules', 'cypress', 'bin', 'cypress');
const args = [cypressCli, 'run', ...process.argv.slice(2)];

const result = spawnSync(process.execPath, args, {
  stdio: 'inherit',
  env: cleanEnv
});

process.exit(result.status === null ? 1 : result.status);
