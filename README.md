概述
Modern UI Flag Support 是一个用于 Modern UI 的纯客户端补丁模组，主要解决国旗 emoji 无法被正确渲染的问题。
在使用 Modern UI 时，国旗不会显示成完整旗帜，而是显示成类似 HK、US、CN 这样的字母组合。这个模组提供了一个简单的 TOML 配置入口，让玩家或整合包作者可以手动声明需要支持的国旗序列。
模组本身不内置完整国旗图集，也不会自动生成国旗图片。它只负责让 Modern UI 识别这些组合 emoji；实际显示用的国旗 PNG 仍然需要通过资源包提供。
使用方法
准备一个资源包，把国旗 PNG 放到：
assets/modernui/emoji/
例如：
assets/modernui/emoji/1f1ed_1f1f0.png
assets/modernui/emoji/1f1fa_1f1f8.png
assets/modernui/emoji/1f1e8_1f1f3.png
然后编辑客户端配置文件：
config/muifs-client.toml
把需要启用的国旗写进去：
flags = [
"1f1ed_1f1f0",
"1f1fa_1f1f8",
"1f1e8_1f1f3"
]
配置项可以不写 .png 后缀。只要配置名称和资源包里的 PNG 文件名对应，就可以被加载。
如果是在游戏运行中修改了配置或资源包，需要重载资源；如果在启动前已经准备好，进游戏后会自动生效。
如何获得国旗和国家地区代码
国旗 emoji 通常由两个 regional indicator code point 组成。可以通过 Unicode 查询网站、emoji code point 工具，或者搜索“某个国家/地区 flag emoji codepoint”来获得。

常见例子：
🇭🇰 -> U+1F1ED U+1F1F0 -> 1f1ed_1f1f0.png
🇺🇸 -> U+1F1FA U+1F1F8 -> 1f1fa_1f1f8.png
🇨🇳 -> U+1F1E8 U+1F1F3 -> 1f1e8_1f1f3.png
🇯🇵 -> U+1F1EF U+1F1F5 -> 1f1ef_1f1f5.png
写文件名时，把 U+ 去掉，改成小写，然后用 _ 连接即可。

注意事项
图片必须是 72x72 的 PNG。尺寸不对的话，Modern UI 可能不会加载这张图，看起来就像配置没有生效。
另外，单个 regional indicator 图片和组合国旗图片不是一回事。Modern UI 可能已经有这些文件：
1f1ed.png
1f1f0.png
但这只能让它显示两个单独的 regional indicator，也就是类似 HK。 如果想显示成完整的香港特别行政区旗，需要的是：
1f1ed_1f1f0.png
简单来说：TOML 配置里写什么，资源包里就要有同名的 72x72 PNG。两边对上，Modern UI 才能把两个 regional indicator 合成一面真正的国旗。