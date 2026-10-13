package archmap.com.architecturemap.mapper;

import archmap.com.architecturemap.pojo.PendingSignup;
import org.apache.ibatis.annotations.*;

@Mapper
public interface PendingSignupMapper {
    @Select("select challenge_id, email, username, password_hash, bio, country, city, code_mac , expires_time, resend_after , attempts, created_time from pendingSignup where email = #{email} for update")
    PendingSignup lockByEmail(String email);

    @Delete("delete from pendingSignup where email = #{email}")
    void deleteByEmail(String email);

    @Insert("""
        insert into pendingSignup
          (challenge_id, email, username, password_hash,
           bio, country, city, code_mac, expires_time,
           resend_after, attempts, created_time)
        values
          (#{challengeId}, #{email}, #{username}, #{passwordHash},
           #{bio,jdbcType=VARCHAR}, #{country,jdbcType=INTEGER},
           #{city,jdbcType=VARCHAR}, #{codeMac}, #{expiresTime},
           #{resendAfter}, #{attempts}, #{createdTime})
        """)
    void insert(PendingSignup pending);

    @Select("select challenge_id, email, username, password_hash, bio, country, city, code_mac , expires_time, resend_after , attempts, created_time from pendingSignup where challenge_id = #{challengeId} for update")
    PendingSignup lockByChallengeId(String challengeId);

    @Update("update pendingSignup set attempts = attempts + 1 where challenge_id = #{challengeId}")
    void incrementAttempts(String challengeId);

    @Delete("delete from pendingSignup where challenge_id = #{challengeId}")
    int deleteByChallengeId(String challengeId);

    @Delete("delete from pendingSignup where expires_time < NOW(6) - INTERVAL 1 DAY")
    int deleteExpired();
}
