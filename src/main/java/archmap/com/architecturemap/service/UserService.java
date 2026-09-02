package archmap.com.architecturemap.service;

import archmap.com.architecturemap.pojo.User;
import archmap.com.architecturemap.vo.LoginInfoVO;

public interface UserService {
    Integer insert(User user);

    void delete(Integer id);

    void update(User user);

    void updateAvatar(User user);

    void updatePassword(User user);

    void updateEmail(User user);

    User searchById(Integer id);

    LoginInfoVO selectByEmailAndPassword(User user);
}
