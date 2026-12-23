# Chinese Punctuation Converter

一个适用于 IntelliJ IDEA 和 PyCharm 的编辑器插件。它在编辑器中把已配置的中文标点转换为英文标点，适用于代码、单行注释、多行注释和其他文本，也会处理输入法提交及粘贴的文本。

## 当前默认规则

插件启用后，默认转换常见中文标点，例如 `，` → `,`、`。` → `.`、`（` → `(`、`）` → `)`、`“` → `"`。

## 使用插件

1. 在 IntelliJ IDEA 或 PyCharm 中打开 **Settings / Preferences | Plugins**。
2. 点击齿轮菜单中的 **Install Plugin from Disk...**，选择本项目 `build/distributions` 目录里的 ZIP 文件。
3. 重启 IDE。
4. 在 **Settings / Preferences | Editor | Chinese Punctuation Converter** 中启用转换并编辑规则。
5. 需要临时保留某个中文符号时，把它的目标设为自己。例如 `，=，` 会保留中文逗号；也可以从 **Tools | Disable Chinese Punctuation Conversion** 临时关闭全部转换，再从相同菜单重新启用。

规则每行一条，格式为 `中文符号=替换符号`。英文等号本身作为目标时写成两个等号，例如 `＝==` 表示 `＝` → `=`。例如：

```text
，=,
。=.
“="
，=，
```

同一个符号出现多次时，最后一条规则生效。无效行会被跳过。

## 构建本地安装包

需要 JDK 17 或更新版本，以及 Gradle 9。当前电脑已有 `D:\Java\jdk17`；在 IDEA/PyCharm 的 **Settings | Build, Execution, Deployment | Build Tools | Gradle** 中把 **Gradle JVM** 指向这个 JDK。系统默认 Java 仍是 Java 8 时，也可以在当前 PowerShell 窗口先设置：

```powershell
$env:JAVA_HOME = 'D:\Java\jdk17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

还需要安装 Gradle 9，或在 IDE 的 Gradle 设置中选择 Gradle 9 的安装目录。

在项目目录运行：

```powershell
gradle buildPlugin
```

生成的 ZIP 位于 `build/distributions/`。将 ZIP 用 **Install Plugin from Disk...** 安装即可。打开项目后也可以在 IDE 的 Gradle 工具窗口运行 `buildPlugin`。

## 发布到 JetBrains Marketplace

1. 首次发布前，把 `build.gradle.kts` 和 `plugin.xml` 里的示例组织名/插件 ID 改成你自己的，并确定长期使用的插件 ID。
2. 用 JDK 17 和 Gradle 9 构建并检查插件，在干净的目标 IDE 实例中通过 **Install Plugin from Disk...** 确认可用。
3. 登录 [JetBrains Marketplace](https://plugins.jetbrains.com/)，创建插件条目并填写说明、兼容 IDE、许可证和版本信息。
4. 第一次发布需要在 Marketplace 网页上手动上传 `build/distributions/` 下的 ZIP。Marketplace 要求插件包签名；按 [插件签名说明](https://plugins.jetbrains.com/docs/intellij/plugin-signing.html) 生成证书和私钥，并通过环境变量 `CERTIFICATE_CHAIN`、`PRIVATE_KEY`、`PRIVATE_KEY_PASSWORD` 提供给 Gradle。
5. 后续更新时递增 `build.gradle.kts` 中的 `version`。在系统环境变量中设置 `PUBLISH_TOKEN`（从 JetBrains Marketplace 生成），再运行：

   ```powershell
   gradle publishPlugin
   ```

   本项目的 Gradle 发布配置从 `PUBLISH_TOKEN` 环境变量读取令牌，不会把令牌写进代码。

更多说明见 [JetBrains 插件发布文档](https://plugins.jetbrains.com/docs/intellij/publishing-plugin.html) 和 [IntelliJ Platform Gradle Plugin 文档](https://plugins.jetbrains.com/docs/intellij/tools-intellij-platform-gradle-plugin.html)。
