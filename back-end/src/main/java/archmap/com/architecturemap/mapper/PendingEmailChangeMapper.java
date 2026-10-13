package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.PendingEmailChange;
import org.apache.ibatis.annotations.*;

@Mapper
public interface PendingEmailChangeMapper {
    @Select("""
        select challenge_id, user_id ,old_email, new_email, code_mac, expires_time, resend_after, attempts, created_time
        from pendingEmailChange where user_id = #{userId} for update
        """)
    PendingEmailChange lockByUserId(Integer userId);

    @Delete("delete from pendingEmailChange where user_id = #{userId}")
    void deleteByUserId(Integer userId);

    @Insert("""
        insert into pendingEmailChange(challenge_id, user_id, old_email, new_email, code_mac, expires_time, resend_after, attempts, created_time)
        values (#{challengeId}, #{userId}, #{oldEmail}, #{newEmail}, #{codeMac}, #{expiresTime}, #{resendAfter}, #{attempts}, #{createdTime})
        """)
    void insert(PendingEmailChange row);

    @Select("""
        select challenge_id, user_id, old_email, new_email, code_mac, expires_time, resend_after, attempts, created_time
        from pendingEmailChange where challenge_id = #{challengeId} for update
        """)
    PendingEmailChange lockByChallengeId(String challengeId);

    @Update("update pendingEmailChange set attempts = attempts + 1 where challenge_id = #{challengeId}")
    void incrementAttempts(String challengeId);

    @Delete("delete from pendingEmailChange where challenge_id = #{challengeId}")
    void deleteByChallengeId(String challengeId);

    @Delete("delete from pendingEmailChange where expires_time < NOW(6) - INTERVAL 1 DAY")
    int deleteExpired();
}
