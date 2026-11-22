package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.mapper.ArchitectureMapper;
import archmap.com.architecturemap.mapper.CommentMapper;
import archmap.com.architecturemap.pojo.Comment;
import archmap.com.architecturemap.service.CommentService;
import archmap.com.architecturemap.vo.CommentSearchByUserVO;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {
    @Autowired
    private CommentMapper commentMapper;
    private Integer pageSize=15; //15

    @Override
    public void insert(Comment comment) {
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        commentMapper.insert(comment);
    }

    @Override
    public void delete(Integer idUser, Integer id) {
        commentMapper.delete(idUser, id);
    }

    @Override
    public CommentSearchByUserVO searchByUser(Integer idUser, Integer page) {
        PageHelper.startPage(page, pageSize);
        List<Comment> list=commentMapper.searchByUser(idUser);
        Page<Comment> p=(Page<Comment>) list;
        return new CommentSearchByUserVO(p.getPages(),p.getTotal(),p.getResult());
    }
}
