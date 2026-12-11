package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.Comment;
import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.service.CommentService;
import archmap.com.architecturemap.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestController
@RequestMapping("/comment")
public class CommentController {
    @Autowired
    private CommentService commentService;

    private Integer currentUserId(String token) {
        try {
            return JwtUtils.getUserId(token);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }
    }

    @PostMapping
    public Result insert(@RequestHeader(value = "token", required = false) String token, @RequestBody Comment comment){
        comment.setIdUser(currentUserId(token));
        commentService.insert(comment);
        log.info("Comment created: userId={}, architectureId={}", comment.getIdUser(), comment.getIdArch());
        return Result.success();
    }

    @DeleteMapping
    public Result delete(@RequestHeader(value = "token", required = false) String token, @RequestParam Integer id){
        Integer idUser=currentUserId(token);
        log.info("delete comment: idUser={}, id={}",idUser, id);
        commentService.delete(idUser, id);
        return Result.success();
    }

    @GetMapping("/user")
    public Result searchByUser(@RequestHeader(value = "token", required = false) String token, @RequestParam Integer page) {
        Integer idUser = currentUserId(token);
        log.info("search comments by user: idUser={}, page={}", idUser, page);
        return Result.success(commentService.searchByUser(idUser, page));
    }



}
