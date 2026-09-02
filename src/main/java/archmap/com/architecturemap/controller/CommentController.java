package archmap.com.architecturemap.controller;

import archmap.com.architecturemap.pojo.Comment;
import archmap.com.architecturemap.pojo.Result;
import archmap.com.architecturemap.service.CommentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/comment")
public class CommentController {
    @Autowired
    private CommentService commentService;

    @PostMapping
    public Result insert(@RequestBody Comment comment){
        log.info("insert comment: {}",comment);
        commentService.insert(comment);
        return Result.success();
    }

    @DeleteMapping
    public Result delete(Integer idUser, Integer id){
        log.info("delete comment: idUser={}, id={}",idUser, id);
        commentService.delete(idUser, id);
        return Result.success();
    }

    @GetMapping("/user")
    public Result searchByUser(Integer idUser,Integer page){
        log.info("search comments by user: idUser={}, page={}", idUser, page);
        return Result.success(commentService.searchByUser(idUser, page));
    }




}
