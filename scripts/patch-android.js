// Menyuntikkan kode native (alarm + input suara) ke proyek android hasil `cap add android`.
const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const app = path.join(root, 'android', 'app', 'src', 'main');
const pkgDir = path.join(app, 'java', 'com', 'taskalarm', 'pro');
const manifestPath = path.join(app, 'AndroidManifest.xml');

if (!fs.existsSync(manifestPath)) {
  console.error('android/ belum ada. Jalankan: npx cap add android');
  process.exit(1);
}

// 1. Java
fs.mkdirSync(pkgDir, { recursive: true });
const javaSrc = path.join(root, 'native', 'java');
for (const f of fs.readdirSync(javaSrc).filter(f => f.endsWith('.java'))) {
  fs.copyFileSync(path.join(javaSrc, f), path.join(pkgDir, f));
  console.log('java  ->', f);
}

// 2. Nada alarm -> res/raw
const raw = path.join(app, 'res', 'raw');
fs.mkdirSync(raw, { recursive: true });
const snd = path.join(root, 'www', 'sounds');
for (const f of fs.readdirSync(snd).filter(f => f.endsWith('.wav'))) {
  fs.copyFileSync(path.join(snd, f), path.join(raw, f));
  console.log('sound ->', f);
}

// 3. Manifest
let m = fs.readFileSync(manifestPath, 'utf8');
if (m.includes('com.taskalarm.pro.PATCHED')) {
  console.log('Manifest sudah dipatch, dilewati.');
  process.exit(0);
}

const perms = [
  'INTERNET', 'VIBRATE', 'WAKE_LOCK', 'POST_NOTIFICATIONS', 'SCHEDULE_EXACT_ALARM',
  'USE_FULL_SCREEN_INTENT', 'SYSTEM_ALERT_WINDOW', 'RECEIVE_BOOT_COMPLETED',
  'FOREGROUND_SERVICE', 'FOREGROUND_SERVICE_MEDIA_PLAYBACK'
];
let top = '\n    <!-- com.taskalarm.pro.PATCHED -->\n';
for (const p of perms) {
  if (!m.includes('android.permission.' + p + '"')) {
    top += `    <uses-permission android:name="android.permission.${p}" />\n`;
  }
}
top += `    <queries>
        <intent><action android:name="android.speech.RecognitionService" /></intent>
        <intent><action android:name="android.speech.action.RECOGNIZE_SPEECH" /></intent>
    </queries>\n`;

const comps = `
        <activity android:name=".AlarmActivity"
            android:exported="false"
            android:launchMode="singleInstance"
            android:excludeFromRecents="true"
            android:showWhenLocked="true"
            android:turnScreenOn="true"
            android:theme="@android:style/Theme.DeviceDefault.NoActionBar" />
        <receiver android:name=".AlarmReceiver" android:exported="false" />
        <receiver android:name=".BootReceiver" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED" />
                <action android:name="android.intent.action.MY_PACKAGE_REPLACED" />
            </intent-filter>
        </receiver>
        <service android:name=".AlarmService"
            android:exported="false"
            android:foregroundServiceType="mediaPlayback" />
    `;

m = m.replace('</application>', comps + '</application>');
m = m.replace('</manifest>', top + '</manifest>');
fs.writeFileSync(manifestPath, m);
console.log('Manifest dipatch.');
