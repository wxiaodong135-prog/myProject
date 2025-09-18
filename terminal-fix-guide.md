# 终端进程启动失败修复指南

## 问题描述
终端进程启动失败，错误信息：
```
A native exception occurred during launch (Cannot launch conpty)。
```

## 解决方案

### 1. Windows Terminal/ConPTY 修复

#### 方法一：重新注册ConPTY
以管理员身份运行PowerShell，执行以下命令：

```powershell
# 检查Windows Terminal是否安装
Get-AppxPackage Microsoft.WindowsTerminal

# 重新注册ConPTY
dism /online /enable-feature /featurename:VirtualMachinePlatform /all /norestart
dism /online /enable-feature /featurename:Microsoft-Windows-Subsystem-Linux /all /norestart

# 重启系统后再次尝试
```

#### 方法二：修复终端配置
1. 打开Windows设置 → 应用 → 已安装的应用
2. 搜索"Windows Terminal"
3. 点击"高级选项" → "修复"
4. 如果问题仍然存在，点击"重置"

### 2. 环境变量检查

确保以下环境变量正确设置：

```batch
# 检查系统环境变量
set PATH
set TERM
set COMSPEC

# 应该包含以下路径（示例）
C:\Windows\System32
C:\Windows
C:\Windows\System32\Wbem
C:\Windows\System32\WindowsPowerShell\v1.0\
```

### 3. 备用解决方案

#### 使用命令提示符代替
如果Windows Terminal无法使用，可以：

1. 直接使用`cmd.exe`作为默认终端
2. 在VS Code设置中修改：
   ```json
   {
     "terminal.integrated.profiles.windows": {
       "Command Prompt": {
         "path": "C:\\Windows\\System32\\cmd.exe"
       }
     }
   }
   ```

#### 使用PowerShell 5.1
```json
{
  "terminal.integrated.profiles.windows": {
    "PowerShell": {
      "source": "PowerShell",
      "args": []
    }
  }
}
```

### 4. 系统文件检查

以管理员身份运行命令提示符：

```cmd
# 检查系统文件完整性
sfc /scannow

# 检查Windows组件
DISM /Online /Cleanup-Image /RestoreHealth
```

### 5. 临时解决方案

在VS Code中：
1. 打开设置 (Ctrl+,)
2. 搜索"terminal integrated shell"
3. 将默认shell改为"Command Prompt"
4. 重启VS Code

## 验证修复

修复后，在VS Code中：
1. 打开新终端 (Ctrl+`)
2. 运行简单命令测试：
   ```bash
   echo "Terminal is working"
   dir
   ```

## 注意事项

- 某些修复需要管理员权限
- 修改系统设置前建议创建还原点
- 如果问题持续，考虑更新Windows系统
- 企业环境可能需要联系IT管理员