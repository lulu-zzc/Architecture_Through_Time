package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.PendingPasswordChange;
import org.apache.ibatis.annotations.*;

@Mapper
public interface PendingPasswordChangeMapper {
    @Select("select challenge_id , user_id, email, code_mac, expires_time, resend_after, attempts, created_time from pendingPasswordChange where user_id = #{userId} for update")
    PendingPasswordChange lockByUserId(Integer userId);

    @Delete("delete from pendingPasswordChange where user_id = #{userId}")
    void deleteByUserId(Integer userId);

    @Insert("""
        insert into pendingPasswordChange (challenge_id, user_id, email, code_mac, expires_time, resend_after, attempts, created_time)
        values (#{challengeId}, #{userId}, #{email}, #{codeMac}, #{expiresTime}, #{resendAfter}, #{attempts}, #{createdTime})
        """)
    void insert(PendingPasswordChange row);

    @Select("select challenge_id, user_id, email, code_mac, expires_time, resend_after, attempts, created_time from pendingPasswordChange where challenge_id = #{challengeId} for update")
    PendingPasswordChange lockByChallengeId(String challengeId);

    @Update("update pendingPasswordChange set attempts = attempts + 1 where challenge_id = #{challengeId}")
    void incrementAttempts(String challengeId);

    @Delete("delete from pendingPasswordChange where challenge_id = #{challengeId}")
    int deleteByChallengeId(String challengeId);

    @Delete("delete from pendingPasswordChange where expires_time < NOW(6) - INTERVAL 1 DAY")
    int deleteExpired();

}
