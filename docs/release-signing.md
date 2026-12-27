# 正式包签名策略

- 正式发布从 `v*` tag 开始使用一把固定的 PKCS#12 release keystore，alias 为 `ithomeadkill-release`。正式 APK 证书 SHA-256：`d1f4a9703966a542bd358fcf1b53c870624f5597b22f254e63a406eae0b12dc1`。
- GitHub Actions 仓库 Secrets 中，`ANDROID_RELEASE_KEYSTORE_B64` 保存 keystore 的 Base64 内容，`ANDROID_RELEASE_KEYSTORE_PASSWORD` 保存密码。tag 构建会先确认 key 与证书指纹，之后用同一 key 签名，并在上传 artifact 前再次核对 APK signer；缺 secret 或证书不匹配时失败关闭，不回退到临时 debug 签名。
- 本机/PR 构建仍使用 Android Debug 测试签名，不能作为正式安装包发布。不得将 keystore 或密码提交到仓库、日志、issue 或聊天。
- Keystore 必须有离线安全备份，长期保留且限制访问。丢失它就无法生成可被既有安装接受的更新；签名轮换必须单独评估迁移，不能悄悄生成替代 key。
- 这把长期密钥是新建的，无法与已发布 v1.4 的临时签名证书匹配。因此 v1.4 用户升级到使用固定密钥的下一正式版前，需先备份应用数据并卸载旧版；Android 不允许直接覆盖升级，卸载可能丢失应用私有设置。下一正式版签出的 key 与此文固定的 SHA-256 必须相同。
