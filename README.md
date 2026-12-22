# 学生选课系统

一个使用 Java 标准库的控制台项目，模拟高校学生的单学期选课。

## 当前进度

程序启动时创建 2 门示例课程，以及学号为 `2024001` 至 `2024050` 的 50 名学生。有效学号可以进入主菜单，无效学号可以重试，输入 `0` 退出。主菜单会提示无效选项。

浏览课程、选课、退课和查询个人课表目前是菜单占位项。后续将补齐 20 门课程，并实现排序、选退课校验、课表和文件保存恢复。

## 代码结构

| 类 | 职责 |
| --- | --- |
| `app.Main` | 创建初始数据并启动控制台菜单。 |
| `model.Course` | 保存课程基本信息与已选人数。 |
| `model.Student` | 保存学号和该生的选课编号集合。 |
| `service.EnrollmentService` | 持有课程和学生数据，按学号查询学生。 |
| `ui.ConsoleMenu` | 读取控制台输入，处理登录和菜单选择。 |

## 编译和运行

安装 JDK 21，在仓库根目录打开 PowerShell，无需安装第三方依赖。

```powershell
$sources = (Get-ChildItem src -Recurse -Filter *.java).FullName
javac -encoding UTF-8 -d out $sources
java -cp out app.Main
```

运行后先输入 `9999999`，确认程序提示重输。随后输入 `2024001` 进入菜单，输入 `0` 退出。
