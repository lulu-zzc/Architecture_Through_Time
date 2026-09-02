package archmap.com.architecturemap.exception;

import archmap.com.architecturemap.pojo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler
    public Result handleException(Exception e){
        log.error("error! Please don't be madddddddd~",e);
        return Result.error("error! Please don't be madddddddd~");
    }
}
