package archmap.com.architecturemap.service;

import archmap.com.architecturemap.pojo.User;
import archmap.com.architecturemap.vo.LoginInfoVO;
import archmap.com.architecturemap.vo.PublicUserVO;

public interface UserService {
    Integer insert(User user);

    void delete(Integer id);

    void update(Integer userId, User user);

    void updateAvatar(Integer userId, User user);

    void updatePassword(Integer userId, String currentPassword, String newPassword);

    //void updateEmail(Integer userId, String currentPassword, String requestedEmail);

    PublicUserVO searchById(Integer id);

    LoginInfoVO selectByEmailAndPassword(User user);

    User searchSelf(Integer userId);
}
