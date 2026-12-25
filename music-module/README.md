# MuseTV 自有音乐模块

- 模块 id / 包名：`com.fongmi.android.oktv.music`，入口 `com.fongmi.android.oktv.music.MusicModule`。
- 与第三方音乐 VPM 完全隔离：同机共存、互不覆盖、互不升级；升级只认自有发布签名。
- 首页仅入口进入；点歌经 `home?openPlayer=1` 直达播放层。
- 播放列表与音源由宿主详情页提供；歌词、图片与声场特效由本模块呈现。
- 默认色调薄荷青绿，首页与播放层同系；听书同接管。

## 构建与签名

需要 JDK 17、Android SDK 36 与 vodplus SDK（`moduleSdk` 指向 SDK 目录）：

```sh
java -classpath <sdk>/dist/wrapper/gradle-wrapper.jar \
  org.gradle.wrapper.GradleWrapperMain -p . bundleReleaseVpm \
  -PmoduleSdk=<sdk> --no-daemon
```

发布签名密钥（RSA 3072，module.pk8/module.pub 原始 DER）由发布者离线保管于本地 `.keys/`（gitignore、永不进仓库），
CI 构建经仓库 Secret `MUSIC_MODULE_PK8_B64`/`MUSIC_MODULE_PUB_B64` 注入 runner 临时目录（`.github/workflows/build-music-module.yml`）。
公钥 DER SHA-256：`b2c8c8bc00435253381523006bb2e916128a1333f459419dd016ef1f23866f90`。后续版本沿用同钥并递增
`versionCode`；换钥会被宿主同 ID 发布者校验拦截。
产物改名为 `com.fongmi.android.oktv.music-1.0.0.vpm` 后上传自有市场 Release，
并同步 market.json 的 size/md5/sha256 与图标 `icons/musetv-music.png`。
