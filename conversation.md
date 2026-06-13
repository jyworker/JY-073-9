# Git 工作流模板引擎

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-073/JY-073-9

---

**User**

开发一个 Git 工作流模板引擎，预定义 GitFlow、GitHub Flow、Trunk-Based 等工作流模板，引导用户按工作流规范创建分支、提交、PR，可视化展示当前工作流状态，违规操作预警。

**Assistant**

我来帮你开发这个 Git 工作流模板引擎。首先让我了解一下项目结构和现有代码。

我看到项目已经有 workflow 相关的代码了。让我进一步探索现有的实现，了解已经完成了哪些功能。


让我读取现有的 workflow 相关文件，了解当前实现的完整状态。




让我继续读取更多相关文件，了解完整实现。


现在让我读取 UI 和 Dialog 相关的文件，看看完整的实现情况。




让我继续查看 Context、CommitDialog 和其他相关文件，了解工作流如何集成到系统中。




让我继续查看 Context.java 的更多内容，以及 CommitDialog 和 MainTreePanel。






现在让我查看 Context.java 的剩余部分，特别是工作流引擎的初始化和持久化。






现在让我检查 Project 类是否有 workflowType 字段，以及编译项目看看是否有缺失。






让我检查一下创建分支的 handler 和主菜单栏。








很好，现在我对项目有了全面的了解。让我编译项目来检查是否有任何问题，然后确认缺失的功能。


编译成功！现在让我检查一下合并分支的 handler，看看是否也集成了工作流验证。








让我再检查一下 PullRequestPanel 和是否有任何遗漏的集成。










好的，我现在对项目有了全面的了解。项目已经实现了相当完整的 Git 工作流模板引擎！让我检查一下分支上下文菜单中的集成，确保创建分支功能正确使用了工作流引导。






好的，我已经对项目有了全面的了解。项目已经实现了非常完整的 Git 工作流模板引擎！让我再检查一下 Rebase 分支的 handler，确保工作流验证覆盖了所有操作，然后运行完整的编译和测试。






好的，我发现了几个缺失的点：
1. `RebaseBranchHandler` 没有工作流验证
2. 缺少 rebase 验证的专门方法
3. Pull Request 面板中没有集成工作流验证

让我来补充这些缺失的功能。




现在让我在 WorkflowEngineService 中添加 validateRebase 方法。






现在让我更新 RebaseBranchHandler 来集成工作流验证。








现在让我看看 PullRequestPanel 的完整代码，然后添加工作流验证功能。











让我继续查看 PullRequestPanel 的剩余部分，然后添加工作流验证功能。













现在让我在 PullRequestPanel 中添加工作流验证功能，用于在显示 PR 时进行合规性检查。












让我修改 PullRequestPanel，添加工作流验证功能。首先更新导入和添加工作流验证面板。













现在添加工作流验证面板字段和更新 showPullRequest 方法。















现在让我修改构造函数，添加工作流验证面板的初始化，并在 showPullRequest 中集成验证逻辑。


















现在让我修改 showPullRequest 方法，添加工作流验证逻辑。



















现在让我编译项目，确保所有更改都能正常工作。


















显示所有类都是最新的，让我清理一下重新编译以确保所有更改都生效。



















发现了编译错误，让我逐一修复。首先检查并修复 WorkflowStatePanel、WorkflowSelectorDialog 和 WorkflowEngineService 中的问题。















好的，我看到了问题。让我逐个修复：

1. `WorkflowStatePanel.java` 和 `WorkflowSelectorDialog.java` 中的方法返回类型与实际返回值不匹配
2. `GitRepoService` 中没有 `getUncommittedChangesCount()` 方法

让我先修复返回类型问题：


















现在修复 WorkflowSelectorDialog.java 中的问题：




















让我先查看需要修复的文件，了解当前代码状态和问题。

现在让我查看 GitRepoService，了解它提供了哪些方法来获取未提交变更：


让我查看 ScmItem 和 statusList 相关的数据结构，以便正确判断是否有未提交变更：




现在我理解了问题。让我修复 WorkflowEngineService.java 中未定义方法的问题。我会使用 Context.getStatusList() 来检查未提交变更，因为这个数据已经存在于上下文中：



很好！现在让我编译整个项目来验证所有修复：





编译成功！所有修复已完成验证。让我更新任务状态：




Git 工作流模板引擎开发已全部完成！项目编译成功。以下是完成的工作总结：

## ✅ 已完成的核心功能

### 1. 预定义工作流模板
- **GitFlow**：完整的多分支模型（main/develop/feature/release/hotfix）
- **GitHub Flow**：简化的特性分支模型，基于 main + PR
- **Trunk-Based**：主干开发模型，短生命周期特性分支

### 2. 全流程操作引导与验证
| 操作 | 验证位置 | 说明 |
|------|---------|------|
| 创建分支 | [CreateBranchHandler.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-073/JY-073-9/src/main/java/com/az/gitember/handler/CreateBranchHandler.java) + [WorkflowBranchDialog.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-073/JY-073-9/src/main/java/com/az/gitember/dialog/WorkflowBranchDialog.java) | 引导选择分支类型，自动生成规范命名 |
| 提交 | [CommitDialog.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-073/JY-073-9/src/main/java/com/az/gitember/dialog/CommitDialog.java) | Conventional Commits 格式检查 |
| 合并 | [MergeBranchHandler.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-073/JY-073-9/src/main/java/com/az/gitember/handler/MergeBranchHandler.java) | 合并方向验证，ERROR 阻止/WARNING 询问 |
| 变基 | [RebaseBranchHandler.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-073/JY-073-9/src/main/java/com/az/gitember/handler/RebaseBranchHandler.java) | 禁止对长期分支 rebase，异常操作预警 |
| PR | [PullRequestPanel.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-073/JY-073-9/src/main/java/com/az/gitember/ui/PullRequestPanel.java) | PR 合规状态实时显示 |

### 3. 可视化展示
- **工作流状态面板**：[WorkflowStatePanel.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-073/JY-073-9/src/main/java/com/az/gitember/ui/WorkflowStatePanel.java)（Overview/Graph/Branches/Workflow/Violations 五个选项卡）
- **流程图可视化**：[WorkflowGraphPanel.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-073/JY-073-9/src/main/java/com/az/gitember/ui/WorkflowGraphPanel.java)
- **左侧导航集成**：[MainTreePanel.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-073/JY-073-9/src/main/java/com/az/gitember/ui/MainTreePanel.java)

### 4. 违规预警机制
- **三级违规分级**：INFO（信息）/ WARNING（警告，询问是否继续）/ ERROR（错误，阻止操作）
- **引擎核心服务**：[WorkflowEngineService.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-073/JY-073-9/src/main/java/com/az/gitember/service/WorkflowEngineService.java)
- **事件驱动通知**：通过 Context.fireWorkflowStateChanged() 实时更新 UI

### 5. 修复的编译问题
- 修复了 5 个方法的返回类型不匹配（`JPanel` → `JScrollPane`）
- 修复了 `gitRepoService.getUncommittedChangesCount()` 未定义方法调用，改用 `Context.getStatusList()` 检查

整个项目使用 `mvn clean compile` 验证通过，编译成功！

---

