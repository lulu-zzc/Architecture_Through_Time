package archmap.com.architecturemap.service.impl;

import archmap.com.architecturemap.mapper.*;
import archmap.com.architecturemap.pojo.User;
import archmap.com.architecturemap.service.UserService;
import archmap.com.architecturemap.utils.JwtUtils;
import archmap.com.architecturemap.utils.PasswordPolicy;
import archmap.com.architecturemap.utils.PasswordUtils;
import archmap.com.architecturemap.vo.LoginInfoVO;
import archmap.com.architecturemap.vo.PublicUserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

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
        PasswordPolicy.validate(user.getPassword());
        user.setPassword(PasswordUtils.hash(user.getPassword()));
        userMapper.insert(user);
        return 0;
    }

    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void delete(Integer id) {
        if (userMapper.haveUser(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        userMapper.delete(id);
        savedArchitectureMapper.deleteWhenDeletingUser(id);
        commentMapper.deleteWhenDeletingUser(id);
        temporaryArchitectureMapper.deleteWhenDeletingUser(id);

        galleryMapper.updateWhenDeletingUser(id);
        likedImageMapper.deleteWhenDeletingUser(id);
    }

    @Override
    public void update(Integer userId, User user) {
        if (userMapper.haveUser(userId) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        user.setUpdateTime(LocalDateTime.now());
        user.setId(userId);
        userMapper.update(user);
    }

    @Override
    public void updateAvatar(Integer userId, User user) {
        user.setId(userId);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateAvatar(user);
    }

    @Override
    public void updatePassword(Integer userId, String currentPassword, String newPassword) {
        PasswordPolicy.validate(newPassword);

        String storedPassword = userMapper.selectPasswordById(userId);
        if (storedPassword == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        if (!PasswordUtils.matches(currentPassword, storedPassword))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Current password is incorrect");

        userMapper.updatePassword(userId, PasswordUtils.hash(newPassword), LocalDateTime.now());
    }

    @Override
    public List<User> searchByIds(List<Integer> ids) {
        return userMapper.searchByIds(ids);
    }

    @Override
    public PublicUserVO searchById(Integer id) {
        if (id == null || id <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid user ID");

        User user = userMapper.searchById(id);
        if (user == null)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");

        return new PublicUserVO(user.getId(), user.getUsername(), user.getAvatar(), user.getBio(), user.getCountry(), user.getCity());
    }

    @Override
    public LoginInfoVO selectByEmailAndPassword(User user) {
        User u=userMapper.selectByEmail(user);
        if(u==null || !PasswordUtils.matches(user.getPassword(), u.getPassword())) return null;

        if (PasswordUtils.isLegacyPlaintext(u.getPassword())) {
            userMapper.updatePassword(u.getId(), PasswordUtils.hash(user.getPassword()), LocalDateTime.now());
        }

        log.info("login successfully, userId={}", u.getId());
        Map<String, Object> claims=new HashMap<>();
        claims.put("id",u.getId());
        claims.put("username",u.getUsername());
        claims.put("avatar",u.getAvatar());
        String jwt= JwtUtils.generatedJwt(claims);
        return new LoginInfoVO(u.getId(),u.getUsername(),u.getAvatar(),jwt, true);
    }

    @Override
    public User searchSelf(Integer userId) {
        User user = userMapper.selectSelfById(userId);
        if (user == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        return user;
    }

}
