package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.PendingEmailLogin;
import org.apache.ibatis.annotations.*;

@Mapper
public interface PendingEmailLoginMapper {
    @Select("""
        select challenge_id, email, user_id, code_mac, expires_time, resend_after, attempts, created_time
        from pendingEmailLogin where email = #{email} for update
        """)
    PendingEmailLogin lockByEmail(String email);

    @Delete("delete from pendingEmailLogin where email = #{email}")
    void deleteByEmail(String email);

    @Insert("""
        insert into pendingEmailLogin (challenge_id, email, user_id, code_mac, expires_time, resend_after, attempts, created_time)
        values (#{challengeId}, #{email}, #{userId,jdbcType=INTEGER}, #{codeMac}, #{expiresTime}, #{resendAfter}, #{attempts}, #{createdTime})
        """)
    void insert(PendingEmailLogin row);

    @Select("""
        select challenge_id, email, user_id, code_mac, expires_time, resend_after, attempts, created_time
        from pendingEmailLogin where challenge_id = #{challengeId} for update
        """)
    PendingEmailLogin lockByChallengeId(String challengeId);

    @Update("update pendingEmailLogin set attempts = attempts + 1 where challenge_id = #{challengeId}")
    void incrementAttempts(String challengeId);

    @Delete("delete from pendingEmailLogin where challenge_id = #{challengeId}")
    int deleteByChallengeId(String challengeId);

    @Delete("delete from pendingEmailLogin where expires_time < NOW(6) - INTERVAL 1 DAY")
    int deleteExpired();

}
