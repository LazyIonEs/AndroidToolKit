package org.tool.kit.feature.junk

import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.defaultScrollbarStyle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.markdownPadding
import java.awt.Dimension
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.tool.kit.domain.junk.JunkManifestActivityLimit
import org.tool.kit.feature.app.ClipboardWriter
import org.tool.kit.shared.generated.resources.Res
import org.tool.kit.shared.generated.resources.icon
import org.tool.kit.shared.generated.resources.junk_copy_host_proguard
import org.tool.kit.shared.generated.resources.junk_copy_host_proguard_done
import org.tool.kit.shared.generated.resources.junk_usage_guide_close
import org.tool.kit.shared.generated.resources.junk_usage_guide_title
import org.tool.kit.theme.AppTheme

internal val RECOMMENDED_HOST_PROGUARD_SNIPPET = """
# 宿主工程建议保留项（放到宿主 app/proguard-rules.pro，而非 AAR 内）
# 默认留空 ''：将允许混淆的类统一拍平到根包，避免他人未改配置时共用同一固定包名
# 若需自定义包名隔离，请为每个项目单独指定互不相同的包名（例如 -repackageclasses 'x.k'）
-repackageclasses ''
-renamesourcefileattribute SourceFile

# 可选：自定义与宿主风格一致的混淆字典
# -obfuscationdictionary dict.txt
# -classobfuscationdictionary class_dict.txt
# -packageobfuscationdictionary pkg_dict.txt
""".trimIndent()

internal fun buildJunkUsageGuideMarkdown(state: JunkCodeUiState): String {
    val fullPkg = listOf(state.single.packageName.trim(), state.single.suffix.trim())
        .filter { it.isNotEmpty() }
        .joinToString(".")
        .ifEmpty { "com.dev.junk.plugin" }
    val limitLabel = when (val lim = state.manifestActivityLimit) {
        JunkManifestActivityLimit.ALL -> "全量（所有生成单元均注册为 Activity）"
        else -> {
            val bounds = lim.jitterBounds(Int.MAX_VALUE)
            "${lim.limit}（±10% 随机浮动：实际注册 ${bounds.first}～${bounds.last} 个）"
        }
    }
    return """
# 垃圾代码生成规则与宿主配置指南

> 当前页面已选择 **Manifest Activity 上限**：`$limitLabel`，目标包前缀示例：`$fullPkg`。

---

## 一、垃圾代码生成核心规则

### 1. 生成模式与产物结构
- **单包 / 批量按大小生成**：支持单 AAR（`0.5–100.0 MB`）与多 AAR（每份 `0.5–10.0 MB`）两类目标体积控制；**单包与批量模式都会为每次/每份生成分配独立的 64 位随机种子**，并从 **256 套差异化档案**中匹配五维架构组合（单包模式每次独立随机抽取 1 套档案；批量模式在同批次内采用无放回均衡分配，确保同批各份 AAR 档案互不重复并错开各维度分布）。
- **纯字节码直出完整 AAR**：内置字节码编排引擎直接在本地生成 `classes.jar`、`AndroidManifest.xml`、`res/`、`assets/`、`R.txt`、`proguard.txt` 与生成清单描述文件，无需依赖本地 Android SDK 环境即可产出可集成压缩归档。

### 2. 包名结构与独立子包根隔离
- **独立子包根隔离**：在填入的包名前缀 `$fullPkg` 下自动派生独立的自然词根包 `$fullPkg.<uniqueRoot>`，并主动规避 `ui / app / base / net / data / common / core / util` 等常见业务子包名。
- **自然词分层子包**：包内公共基座、页面主类及关联辅助类按自然词领域路径组织，避免生成固定可枚举的前缀路径或全包共用字符特征；即使填入与宿主业务代码相同的前缀，两者在包路径与混淆规则作用域上依然完全隔离。

### 3. 差异化架构档案与安全字节码体系
- **五维档案与正交方法体制**：每份 AAR 按种子分配**角色配比 / 输入模型 / 调用拓扑 / 程序结构 / 状态模型**五维组合，并从 **45 套分属 9 个正交体制**的字节码方法族中仅激活 3 个互不重叠的体制生成多态计算逻辑。
- **强类型调用网**：围绕每个生成单元协同生成 `Dto`、`Converter`、`Validator`、`Utility`、`Collection`、`Config`、`CustomView`、`Interface` 以及按条件启用的 `Fragment`，通过字段读写、方法调用与分支调度组成真实可达的方法图。
- **安全指令子集**：全部字节码与常量生成严格限定在 `minSdk >= 21` 安全指令子集内，不引入网络请求、文件 IO、系统日志、弹窗提示或任何敏感权限调用。

### 4. Manifest Activity 上限与普通类分流（±10% 随机浮动）
- 写入 `AndroidManifest.xml` 的 `<activity>` 会被 AGP 自动生成的 `aapt_rules.txt` 保留原始类名而无法重命名。
- 选择 **`32 / 64 / 128（默认）/ 256 / 512`** 时：
  - 系统在所选上限的 **90%～110%** 区间内按种子随机确定实际注册到 `AndroidManifest.xml` 与 `res/layout/` 的 Activity 数量（如默认 `128` 会落在 `115～141` 个）；
  - 其余用于达到目标体积与方法数的单元自动编译为**普通业务类**（保留同等复杂度的多态方法体与 `execute(I)I` 调用链路，但不继承 `Activity`、不占用 `AndroidManifest.xml` 与额外布局资源），在宿主 Release 构建阶段可随宿主代码一同被 R8 充分混淆与路径拍平。
- 选择 **`全量`** 时：所有生成单元全部作为 Activity 注册进清单。

### 5. 独立资源命名空间、动态布局与资源池
- 为 AAR 分配独立的 `resourceNamespace`，仅对真正注册进清单的 Activity 生成结构、容器嵌套、自定义 View、颜色、尺寸与文案随机组合的布局 XML。
- 按资源预算生成自然命名的 `drawable / anim / values / assets` 资源池并自动维持与代码间的真实引用关系，避免固定模板路径与静态字面量特征。

### 6. 自动内嵌 `proguard.txt` 消费规则
- 生成的 `.aar` 根目录默认自带作用域严格收敛到 `$fullPkg.<uniqueRoot>.**` 的消费规则：

```proguard
-keep,allowobfuscation class $fullPkg.<uniqueRoot>.** {
    *;
}
-dontwarn $fullPkg.<uniqueRoot>.**
```

- **作用**：
  1. 在宿主开启 R8 压缩裁剪时保住全部生成类与方法体不被当作无用代码删除，维持预期包体增幅；
  2. 通过 `allowobfuscation` 允许 R8 重命名包路径、类名、方法名与字段名；
  3. 只约束 `$fullPkg.<uniqueRoot>.**`，不会误伤同前缀下宿主自身业务代码的混淆与裁剪。

---

## 二、希望宿主工程配合的配置项（推荐）

由于 AAR 内嵌规则无法替代宿主工程的全局优化选项，建议在**宿主 App 自身的 Gradle 构建脚本与 `proguard-rules.pro`** 中按需配置以下项目：

### 1. Gradle Release 配置（`app/build.gradle.kts` / `build.gradle`）
```kotlin
android {
    defaultConfig {
        minSdk = 21 // minSdk >= 21 原生支持 MultiDex，无需额外分包兼容配置
    }
    buildTypes {
        release {
            isMinifyEnabled = true     // 推荐开启：启用 R8，使 allowobfuscation 生效并重命名辅助类与方法
            // isShrinkResources = true // 可选开启：压缩未用资源并短化 res/ 物理路径（如 res/-0.xml）
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
```
- **`isMinifyEnabled = true`（推荐开启）**：只有开启 R8 代码压缩与混淆，`proguard.txt` 中的 `allowobfuscation` 才会将辅助类、方法名与字段名统一混淆，同时保留生成体量。
- **`isShrinkResources = true`（可选开启）**：开启后 AGP 会进一步优化打包资源并将 `res/` 路径短化（如 `res/-0.xml`）；若宿主或第三方 SDK 存在大量 `Resources.getIdentifier()` 动态按名读取资源且尚未补充 `tools:keep` 白名单，可按需暂保持关闭，待白名单完备后再开启。

### 2. 宿主 `proguard-rules.pro` 建议规则（点击左下角按钮可一键复制）
```proguard
# 将允许混淆的类（包含宿主混淆类与 AAR 内非 Activity 辅助类）拍平到根包，避免共用固定包名特征
# 若需指定自定义隔离包名，请勿直接复用统一名字，每个项目请分别设置不同名称
-repackageclasses ''

# 统一替换类调试属性中的 SourceFile 名称，隐藏原始文件名线索
-renamesourcefileattribute SourceFile

# 可选：接入与宿主风格一致的混淆字典
# -obfuscationdictionary dict.txt
# -classobfuscationdictionary class_dict.txt
# -packageobfuscationdictionary pkg_dict.txt
```
- **为什么要默认使用 `-repackageclasses ''`（留空）**：若统一写成固定名称（例如 `'o'`），不同项目在直接复制规则未修改时容易形成相同的根包特征；留空会让 R8 将允许混淆的类直接拍平到默认根包，既能抹除层级包路径特征，又避免跨项目撞上同一个自定义包名。如确实需要指定包名，请每个宿主工程各自设置不同的随机短包名。
- **解释 `-renamesourcefileattribute SourceFile`**：统一擦除类文件中的源文件调试属性。

### 3. 如需继续隐藏 `resources.arsc` 资源索引名（进阶可选）
- `proguard.txt` 与 AGP 资源优化默认处理代码命名与物理文件路径；如需进一步混淆 `resources.arsc` 内的资源条目名称，可在宿主集成打包链路中按需接入 **AabResGuard** 或 **Matrix-ResourceGuard**（注意保留宿主动态查找资源的白名单）。

### 4. 千万不要写入宿主或 AAR 的危险规则
- 禁止添加全局 `-dontobfuscate`、`-dontoptimize`、`-dontshrink`（会导致代码明文暴露且体积失控）。
- 禁止写全包宽泛规则（如 `-keep class $fullPkg.** { *; }` 不限子包或去掉 `allowobfuscation`）——这会把同前缀下的宿主业务代码一起锁死，失去混淆与死代码裁剪能力。
""".trimIndent()
}

/** 独立桌面窗口：使用 Markdown 渲染展示垃圾代码生成核心规则及推荐宿主配置。 */
@Composable
internal fun JunkUsageGuideWindow(
    state: JunkCodeUiState,
    useDarkTheme: Boolean,
    focusRequest: Int = 0,
    onDismiss: () -> Unit,
) {
    val clipboard = koinInject<ClipboardWriter>()
    val scope = rememberCoroutineScope()
    val windowState = rememberWindowState(
        position = WindowPosition(Alignment.Center),
        size = DpSize(860.dp, 680.dp),
    )
    Window(
        onCloseRequest = onDismiss,
        state = windowState,
        title = stringResource(Res.string.junk_usage_guide_title),
        icon = painterResource(Res.drawable.icon),
    ) {
        SideEffect { window.minimumSize = Dimension(680, 480) }
        LaunchedEffect(focusRequest) {
            if (focusRequest > 0) {
                windowState.isMinimized = false
                window.toFront()
                window.requestFocus()
            }
        }
        AppTheme(useDarkTheme) {
            JunkUsageGuideContent(
                markdown = remember(state.manifestActivityLimit, state.single.packageName, state.single.suffix) {
                    buildJunkUsageGuideMarkdown(state)
                },
                onCopyHostProguard = {
                    scope.launch { clipboard.write(RECOMMENDED_HOST_PROGUARD_SNIPPET) }
                },
                onClose = onDismiss,
            )
        }
    }
}

@Composable
internal fun JunkUsageGuideContent(
    markdown: String,
    onCopyHostProguard: () -> Unit,
    onClose: () -> Unit,
) {
    val scrollState = rememberScrollState()
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(2000)
            copied = false
        }
    }
    Surface(modifier = Modifier.fillMaxSize().testTag("junk-usage-guide-content")) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                SelectionContainer {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(horizontal = 24.dp, vertical = 18.dp),
                    ) {
                        Markdown(
                            content = markdown,
                            typography = markdownTypography(
                                h1 = MaterialTheme.typography.headlineSmall,
                                h2 = MaterialTheme.typography.titleLarge,
                                h3 = MaterialTheme.typography.titleMedium,
                                h4 = MaterialTheme.typography.titleSmall,
                                text = MaterialTheme.typography.bodyMedium,
                                paragraph = MaterialTheme.typography.bodyMedium,
                                ordered = MaterialTheme.typography.bodyMedium,
                                bullet = MaterialTheme.typography.bodyMedium,
                                list = MaterialTheme.typography.bodyMedium,
                                textLink = TextLinkStyles(
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = TextDecoration.Underline,
                                    ).toSpanStyle(),
                                ),
                            ),
                            padding = markdownPadding(listItemTop = 2.dp, listItemBottom = 2.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                VerticalScrollbar(
                    adapter = rememberScrollbarAdapter(scrollState),
                    modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                    style = defaultScrollbarStyle().copy(
                        unhoverColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        hoverColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    ),
                )
            }
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = {
                        onCopyHostProguard()
                        copied = true
                    },
                    modifier = Modifier.testTag("junk-copy-host-proguard"),
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                    Text(
                        stringResource(
                            if (copied) Res.string.junk_copy_host_proguard_done else Res.string.junk_copy_host_proguard
                        )
                    )
                }
                Button(onClick = onClose, modifier = Modifier.testTag("junk-usage-guide-close")) {
                    Text(stringResource(Res.string.junk_usage_guide_close))
                }
            }
        }
    }
}
