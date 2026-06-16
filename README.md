# XXL-OPERATE-LOG

## 项目简介
XXL-OPERATE-LOG是一个基于Spring AOP的轻量级操作日志记录框架，用于便捷地记录系统中的操作行为。通过简单的注解配置，即可实现对方法执行的全生命周期监控和日志记录，支持自定义日志存储方式。

## 功能特性
- ✅ 基于注解的声明式日志记录，使用简单
- ✅ 支持记录操作模块、操作类型、操作描述
- ✅ 自动记录请求参数、返回结果（可配置）
- ✅ 自动记录请求URL、请求方式、客户端IP、服务端IP
- ✅ 支持记录操作耗时、操作状态、异常信息
- ✅ 异步记录日志，不影响业务流程性能
- ✅ 提供自定义日志存储接口，支持多种存储方式
- ✅ 支持Spring Boot自动配置，开箱即用

## 快速开始

### 环境要求
- JDK 11+
- Spring Boot 2.7.x+
- Maven 3.6.x+

### 安装

#### Maven依赖
在项目的pom.xml文件中添加以下依赖：

```xml
<dependency>
    <groupId>com.xxl</groupId>
    <artifactId>xxl-operate-log-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 配置

#### 1. 启用自动配置
Spring Boot项目会自动加载starter，无需额外配置。

#### 2. 实现日志存储接口
创建一个类实现`OperateLogService`接口，自定义日志的存储方式（如MySQL、Elasticsearch等）：

```java
import com.xxl.operate.log.beans.OperateLogRecord;
import com.xxl.operate.log.service.OperateLogService;
import org.springframework.stereotype.Service;

@Service
public class MyOperateLogService implements OperateLogService {
    
    @Override
    public void saveOperateLog(OperateLogDTO logDTO) {
        // 实现日志存储逻辑
        // 例如：保存到数据库、写入文件、发送到消息队列等
        System.out.println("保存操作日志: " + logDTO);
    }
}
```

## 使用示例

### 基本使用
在需要记录日志的方法上添加`@OperateLog`注解：

```java
import com.xxl.operate.log.annotation.OperateLog;
import com.xxl.operate.log.enums.BusinessType;
import com.xxl.operate.log.enums.OperatorType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {
    
    @PostMapping("/user/add")
    @OperateLog(module = "用户管理", operationType = BusinessType.INSERT, operationDesc = "新增用户", recordResult = true)
    public User addUser(@RequestBody User user) {
        // 业务逻辑
        return user;
    }
    
    @PostMapping("/user/update")
    @OperateLog(module = "用户管理", operationType = BusinessType.UPDATE, operationDesc = "更新用户")
    public boolean updateUser(@RequestBody User user) {
        // 业务逻辑
        return true;
    }
    
    @PostMapping("/user/delete")
    @OperateLog(module = "用户管理", operationType = BusinessType.DELETE, operationDesc = "删除用户", operatorType = OperatorType.MOBILE)
    public boolean deleteUser(@RequestBody Long userId) {
        // 业务逻辑
        return true;
    }
}
```

### 高级配置

#### 自定义操作人信息
在实际项目中，通常需要从登录上下文获取操作人信息。可以通过以下方式自定义：

1. 修改`OperateLogAspect`类中的`fillLogInfo`方法，替换示例的操作人信息：

```java
// 3.7 操作人信息（从登录上下文获取）
// 示例：从ThreadLocal或Spring Security中获取
logDTO.setOperatorId(getCurrentUserId());
logDTO.setOperatorName(getCurrentUserName());
```

#### 配置日志记录选项
可以根据需要配置是否记录请求参数、返回结果：

```java
@OperateLog(
    module = "订单管理", 
    operationType = BusinessType.INSERT, 
    operationDesc = "创建订单",
    recordParams = true,  // 记录请求参数
    recordResult = true,  // 记录返回结果
    ignoreException = false  // 异常时也记录日志
)
public Order createOrder(@RequestBody Order order) {
    // 业务逻辑
    return order;
}
```

## 核心API说明

### 注解参数

| 参数名 | 类型 | 默认值 | 描述 |
|--------|------|--------|------|
| module | String | "" | 操作模块 |
| operationType | BusinessType | OTHER | 操作类型（如：INSERT、UPDATE、DELETE等） |
| operationDesc | String | "" | 操作描述 |
| recordParams | boolean | true | 是否记录请求参数 |
| recordResult | boolean | false | 是否记录返回结果 |
| ignoreException | boolean | false | 是否忽略异常（异常时是否记录日志） |
| operatorType | OperatorType | MANAGE | 操作人类别（如：后台用户、手机端用户） |

### 枚举类型

#### BusinessType（操作类型）
- OTHER：其它
- INSERT：新增
- UPDATE：修改
- DELETE：删除
- GRANT：授权
- EXPORT：导出
- IMPORT：导入
- FORCE：强退
- GENCODE：生成代码
- CLEAN：清空
- LOGIN：登录

#### OperatorType（操作人类别）
- OTHER：其它
- MANAGE：后台用户
- MOBILE：手机端用户

### 接口扩展

#### OperateLogService（日志存储接口）
```java
public interface OperateLogService {
    /**
     * 保存操作日志
     * @param logDTO 日志DTO
     */
    void saveOperateLog(OperateLogDTO logDTO);
}
```

## 注意事项
1. 日志记录默认采用异步方式，避免影响业务性能
2. 生产环境建议使用线程池或消息队列代替直接创建线程
3. 记录返回结果时注意敏感数据的保护
4. 异常信息会被截断，最长保留500个字符
5. 如果未实现`OperateLogService`接口，日志会输出到控制台但不会持久化

## 许可证
MIT License

## 贡献
欢迎提交Issue和Pull Request！

## 联系方式
- 作者：XXL
- 日期：2026-01-13



https://tech.meituan.com/2021/09/16/operational-logbook.html

https://juejin.cn/post/7529545382826688552

https://github.com/mouzt/mzt-biz-log

https://gitee.com/yudaocode/mzt-biz-log