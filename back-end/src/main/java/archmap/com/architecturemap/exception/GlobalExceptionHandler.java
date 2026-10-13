package archmap.com.architecturemap.exception;

import archmap.com.architecturemap.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final String[] ERROR_MESSAGES = {
            "掐指一算，你此刻的浏览姿势可能与本服务器五行相克。请起立，向东方拜三拜，然后 [刷新页面] 破解此劫。",
            "代码刚刚拉了稀，我们的开发人员正在一边痛哭一边打扫战场。请给他们一点提裤子的时间，或者尝试[刷新]一下。",
            "根据最新研究表明，系统刚才确实崩溃了。崩溃的原因是因为它没能保持正常运行。为了让它重新正常，建议你执行一次‘让它重新运行’的操作（指[刷新]）。",
            "Oops! We spilled digital coffee on the server. Cleaning it up now.",
            "我们保证，这是经过精心设计、多次测试才遗留下来的高级 Bug。恭喜你触发了它，去买张彩票吧，顺便[刷新]一下。",
            "Oops! Please dont be mad~ 般若波罗密多心经观自在菩萨,行深般若波罗密多时,照见五蕴皆空,度一切苦厄。舍利子, 色不异空, 空不异色, 色即是空, 空即是色; 受想行识, 亦复如是。 舍利子, 是诸法空相: 不生不灭, 不垢不净, 不增不减。 是故空中无色, 无受想行识。无眼耳鼻舌身意, 无色声香味触法。无眼界 乃至无意识界无无明 亦无无明尽。 乃至无老死 亦无老死尽无苦集灭道 无智亦无得",
            "有点小意外，但你的操作没有问题。",
            "在您观察这个页面之前，它既是好的又是坏的。不幸的是，在您点击的瞬间，它塌缩成了一个 Bug。请 [重新观测(刷新)]以改变其概率分布。",
            "其实是资深架构师写的 Bug。为了保住他的头发，请点击[刷新]帮他瞒过去，谢谢合作。",
            "根据日志显示，刚才发生了一件非常神秘的事。我们甚至不知道该怎么给这个 Bug 命名。要不你[再点一次]，看看它会不会由于不好意思而自己变好？"
    };

    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        int index = ThreadLocalRandom.current().nextInt(ERROR_MESSAGES.length);
        log.error("Unexpected server error; message={}", ERROR_MESSAGES[index], e);
        return Result.error(ERROR_MESSAGES[index]);
    }
}
