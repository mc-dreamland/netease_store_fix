# NetEase Store Buy Fix

NeoForge 1.21.11 客户端 mod：网易商城购买成功后，重新向服务端发送 `storemod:buy` 包。

## 背景

网易官方 mod `netease_official` 1.21.11 版中，启动器发来的「购买成功」通知（SMID 263）由 `ReplyStoreNotify` 处理，但其 `handler()` 只记录日志：

```
Store notification send skipped - networking API migration required
```

不再向服务端发包，依赖该包发货/确认购买的服务端插件因此收不到通知。

本 mod 不修改网易的 jar，而是在启动时把 SMID 263 的处理器替换为自己的实现，用 NeoForge payload API 补回发包。

## 线上格式

与 1.20.1 版 `netease_official` 逐字节一致，服务端插件无需改动：

| 项目 | 值 |
|---|---|
| 通道 | `storemod:buy` |
| 方向 | 客户端 → 服务端 |
| 包体 | 1 字节 `0x63`（99） |
| 触发 | 启动器发来 SMID 263（购买成功） |

1.20.1 版使用 Forge `SimpleChannel`（协议版本 `"1.0"`），`StoreNotifyMessage` 以判别符 99 注册且没有编码器，所以包体只有这 1 个判别符字节。

## 工作方式

1. `RegisterPayloadHandlersEvent`：以 `registrar("1.0").optional().playToServer(...)` 注册 `storemod:buy`。`optional()` 保证连接没有该通道的原版或 NeoForge 服务器时不会被拒。
2. `FMLClientSetupEvent`：若 `netease_official` 已注册 SMID 263，就将其替换为 `ReplyStoreBuy`。网易只在网络服（`GameType == 2`）注册 263，本 mod 沿用这一条件；因为是替换而非新增，即使网易日后自己修复，也只会发一次包。
3. 收到 SMID 263 时：
   - 没有服务器连接 → 跳过，记 WARN
   - 服务端未声明 `storemod:buy` → 跳过，记 WARN
   - 否则 `ClientPacketDistributor.sendToServer` 发包

### 服务端要求

服务端必须声明 `storemod:buy` 通道，否则客户端不会发包。这是 NeoForge 的限制：未声明的通道会被 `NetworkRegistry.checkPacket` 拒绝发送，而 NeoForge 服务端收到未知通道会直接断开玩家连接。

- Bukkit / Spigot / Paper：插件调用 `Messenger#registerIncomingPluginChannel(plugin, "storemod:buy", listener)` 即可，玩家进服时服务端会通过 `minecraft:register` 声明。
- 代理（BungeeCord / Velocity）：需要把后端的 `minecraft:register` 转发给客户端，或由代理自己声明该通道。
- NeoForge 服务端：需要有 mod 注册同名 payload。

## 安装

将 `netease_store_fix-1.0.0.jar` 放进客户端 `mods` 目录，与 `netease_official` 一起加载。

依赖：

- Minecraft `1.21.11`
- NeoForge `21.11.45+`
- `netease_official` `1.21.11+`（必需，仅客户端）

注意：网易启动器管理 `mods` 目录，同步时可能会删除它不认识的文件。

## 验证

查看 `logs/latest.log`：

| 日志 | 含义 |
|---|---|
| `Replaced store notification handler 263; purchases now send storemod:buy` | 启动时替换成功（仅网络服出现） |
| `Sent storemod:buy for store purchase` | 购买后已发包 |
| `Server has not registered storemod:buy; store purchase notification not sent` | 服务端未声明通道，未发包 |
| `Store purchase notification received without a server connection; storemod:buy not sent` | 不在服务器中，未发包 |

## 构建

需要 JDK 21。`build.sh` 直接用 `javac` 编译，依赖本地网易 NeoForge 实例的 `libraries` 目录，并假定本工程位于实例根目录下，即 `<实例>/netease_store_fix/`：

```bash
bash build.sh
# 产物：build/netease_store_fix-1.0.0.jar
```

编译用到的库（相对 `../libraries`）：NeoForge `21.11.45` universal、`minecraft-client-patched 21.11.45`、FancyModLoader `loader 10.0.36`（网易的 `com.netease.mc.mod.network.*` 类也在其中）、mergetool api、bus、netty、slf4j、mojang logging。

## 源码结构

| 文件 | 作用 |
|---|---|
| `NeteaseStoreFix.java` | mod 入口：注册 payload，替换 SMID 263 处理器 |
| `ReplyStoreBuy.java` | 继承网易的 `Reply`，在 `handler()` 中检查通道后发包 |
| `StoreBuyPayload.java` | `storemod:buy` payload 及其编解码（单字节 `0x63`） |
