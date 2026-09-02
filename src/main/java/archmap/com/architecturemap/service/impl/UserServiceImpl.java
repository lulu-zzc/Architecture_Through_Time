package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.mapper.*;
import archmap.com.architecturemap.pojo.User;
import archmap.com.architecturemap.service.UserService;
import archmap.com.architecturemap.utils.JwtUtils;
import archmap.com.architecturemap.vo.LoginInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SavedArchitectureMapper savedArchitectureMapper;
    @Autowired
    private LikedImageMapper likedImageMapper;
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private TemporaryArchitectureMapper temporaryArchitectureMapper;
    @Autowired
    private GalleryMapper galleryMapper;

    @Transactional(rollbackFor = {Exception.class})
    @Override
    public Integer insert(User user) {
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        if(userMapper.haveUserByEmail(user.getEmail())!=null) return 1;
        if(userMapper.haveUserByUsername(user.getUsername())!=null) return 2;
        userMapper.insert(user);
        return 0;
    }

    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void delete(Integer id) {
        userMapper.delete(id);
        savedArchitectureMapper.deleteWhenDeletingUser(id);
        commentMapper.deleteWhenDeletingUser(id);
        temporaryArchitectureMapper.deleteWhenDeletingUser(id);

        galleryMapper.updateWhenDeletingUser(id);
        likedImageMapper.deleteWhenDeletingUser(id);
    }

    @Override
    public void update(User user) {
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
    }

    @Override
    public void updateAvatar(User user) {
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateAvatar(user);
    }

    @Override
    public void updatePassword(User user) {
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updatePassword(user);
    }

    @Override
    public void updateEmail(User user) {
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateEmail(user);
    }

    @Override
    public User searchById(Integer id) {
        return userMapper.searchById(id);
    }

    @Override
    public LoginInfoVO selectByEmailAndPassword(User user) {
        User u=userMapper.selectByEmailAndPassword(user);
        if(u==null) return null;

        log.info("login successfully, user={}", u);
        Map<String, Object> claims=new HashMap<>();
        claims.put("id",u.getId());
        claims.put("username",u.getUsername());
        claims.put("avatar",u.getAvatar());
        String jwt= JwtUtils.generatedJwt(claims);
        return new LoginInfoVO(u.getId(),u.getUsername(),u.getAvatar(),jwt);
    }

}
