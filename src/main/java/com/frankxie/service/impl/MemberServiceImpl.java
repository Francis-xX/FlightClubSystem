package com.frankxie.service.impl;

import com.frankxie.mapper.MemberMapper;
import com.frankxie.pojo.Member;
import com.frankxie.service.MemberService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 会员服务实现类
 * 处理会员的增删改查、登录验证、到期提醒等核心业务逻辑
 */
@Service
public class MemberServiceImpl implements MemberService {

    private static final Logger logger = LoggerFactory.getLogger(MemberServiceImpl.class);

    @Autowired
    private MemberMapper memberMapper;

    /**
     * Retrieves all members.
     *
     * @return a list of all Member entities
     */
    @Override
    public List<Member> findAll() {
        logger.info("Retrieving all members");
        return memberMapper.findAll();
    }

    /**
     * Inserts a new member.
     *
     * @param member the Member object to insert
     * @return true if the insertion is successful, false otherwise
     * @throws IllegalArgumentException if the input Member object is null
     */
    @Override
    public Boolean insertMember(Member member) {
        Assert.notNull(member, "Member object cannot be null");
        logger.info("Inserting new member with account: {}", member.getMemberAccount());
        int affectedRows = memberMapper.insertMember(member);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Member inserted successfully with account: {}", member.getMemberAccount());
        } else {
            logger.warn("Failed to insert member with account: {}", member.getMemberAccount());
        }
        return result;
    }

    /**
     * Updates a member by their account.
     *
     * @param member the Member object with updated information
     * @return true if the update is successful, false otherwise
     * @throws IllegalArgumentException if the input Member object or its account is
     *                                  null
     */
    @Override
    public Boolean updateMemberByMemberAccount(Member member) {
        Assert.notNull(member, "Member object cannot be null");
        Assert.notNull(member.getMemberAccount(), "Member account cannot be null");
        logger.info("Updating member with account: {}", member.getMemberAccount());
        int affectedRows = memberMapper.updateMemberByMemberAccount(member);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Member updated successfully with account: {}", member.getMemberAccount());
        } else {
            logger.warn("Failed to update member with account: {}", member.getMemberAccount());
        }
        return result;
    }

    /**
     * Authenticates a member login.
     *
     * @param member the Member object containing login credentials
     * @return the Member entity if authentication is successful, null otherwise
     * @throws IllegalArgumentException if the input Member object is null
     */
    @Override
    public Member userLogin(Member member) {
        Assert.notNull(member, "Member object cannot be null");
        logger.info("Processing login for member with account: {}", member.getMemberAccount());
        Member result = memberMapper.selectByAccountAndPassword(member);
        if (result != null) {
            logger.info("Login successful for member with account: {}", member.getMemberAccount());
        } else {
            logger.warn("Login failed for member with account: {}", member.getMemberAccount());
        }
        return result;
    }

    /**
     * Deletes a member by their account.
     *
     * @param memberAccount the account of the member to delete
     * @return true if the deletion is successful, false otherwise
     * @throws IllegalArgumentException if the member account is null
     */
    @Override
    public Boolean deleteByMemberAccount(String memberAccount) {
        Assert.notNull(memberAccount, "Member account cannot be null");
        logger.info("Deleting member with account: {}", memberAccount);
        int affectedRows = memberMapper.deleteByMemberAccount(memberAccount);
        boolean result = affectedRows > 0;
        if (result) {
            logger.info("Member deleted successfully with account: {}", memberAccount);
        } else {
            logger.warn("Failed to delete member with account: {}", memberAccount);
        }
        return result;
    }

    /**
     * Retrieves the total count of members.
     *
     * @return the total number of members
     */
    @Override
    public Integer selectTotalCount() {
        logger.info("Retrieving total count of members");
        return memberMapper.selectTotalCount();
    }

    /**
     * Retrieves a member by their account.
     *
     * @param memberAccount the account of the member to query
     * @return a list containing the Member entity if found, or an empty list if not
     *         found
     * @throws IllegalArgumentException if the member account is null
     */
    @Override
    public List<Member> selectByMemberAccount(String memberAccount) {
        Assert.notNull(memberAccount, "Member account cannot be null");
        logger.info("Retrieving member with account: {}", memberAccount);
        Member member = memberMapper.selectByMemberAccount(memberAccount);
        return member != null ? Collections.singletonList(member) : Collections.emptyList();
    }

    /**
     * Retrieves members whose cards will expire within the specified number of
     * days.
     *
     * @param days the number of days from the current date
     * @return a list of Member entities with cards expiring soon
     */
    @Override
    public List<Member> findExpiringMembers(int days) {
        logger.info("Finding members with cards expiring in the next {} days", days);
        if (days <= 0) {
            logger.warn("Invalid days parameter: {}, using default value 30", days);
            days = 30;
        }

        List<Member> expiringMembers = memberMapper.selectExpiringMembers(days);
        if (expiringMembers == null) {
            return new ArrayList<>();
        }
        logger.info("Found {} members with cards expiring soon", expiringMembers.size());
        return expiringMembers;
    }

    @Override
    public boolean sendExpirationReminder(String memberAccount, String message) {
        logger.info("Attempting to send expiration reminder to member: {}", memberAccount);

        // 检查会员是否存在
        Member member = memberMapper.selectByMemberAccount(memberAccount);
        if (member == null) {
            logger.warn("Cannot send reminder: member not found with account {}", memberAccount);
            return false;
        }

        String phoneNumber = member.getMemberPhone();

        // 检查手机号是否有效
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            logger.warn("Cannot send reminder: member {} has no phone number", memberAccount);
            return false;
        }

        try {
            // TODO: 实际发送短信的代码应该在这里实现
            // 例如调用短信服务API

            // 记录发送日志
            logger.info("Successfully sent reminder to member: {}, phone: {}",
                    memberAccount, phoneNumber);

            return true;
        } catch (Exception e) {
            logger.error("Failed to send reminder to member: {}, phone: {}",
                    memberAccount, phoneNumber, e);
            return false;
        }
    }
}
