package archmap.com.architecturemap.service;

import archmap.com.architecturemap.pojo.Comment;
import archmap.com.architecturemap.vo.CommentSearchByUserVO;

import java.util.List;

public interface CommentService {
    void insert(Comment comment);

    void delete(Integer idUser, Integer id);

    CommentSearchByUserVO searchByUser(Integer idUser, Integer page);

}
