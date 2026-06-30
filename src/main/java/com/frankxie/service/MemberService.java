package com.frankxie.service;

import com.frankxie.pojo.Member;

import java.util.List;

/**
 * 会员服务接口
 * 提供会员的增删改查、登录验证、到期提醒等核心业务功能
 */
public interface MemberService {

    /** 查询所有会员信息 */
    List<Member> findAll();

    /** 新增会员 */
    Boolean insertMember(Member member);

    /** 根据会员账号修改会员信息 */
    Boolean updateMemberByMemberAccount(Member member);

    /** 会员登录验证 */
    Member userLogin(Member member);

    /** 根据会员账号删除会员 */
    Boolean deleteByMemberAccount(String memberAccount);

    /** 查询会员总数 */
    Integer selectTotalCount();

    /** 根据会员账号查询会员 */
    List<Member> selectByMemberAccount(String memberAccount);

    /** 查询指定天数内即将到期的会员 */
    List<Member> findExpiringMembers(int days);

    /** 向指定会员发送到期提醒通知 */
    boolean sendExpirationReminder(String memberAccount, String message);

}
