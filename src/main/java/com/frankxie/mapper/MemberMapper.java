package com.frankxie.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.frankxie.pojo.Member;

@Mapper
public interface MemberMapper {

    List<Member> findAll();

    int insertMember(Member member);

    int updateMemberByMemberAccount(Member member);

    Member selectByAccountAndPassword(Member member);

    int deleteByMemberAccount(String memberAccount);

    Integer selectTotalCount();

    Member selectByMemberAccount(String memberAccount);

    List<Member> selectExpiringMembers(@Param("days") int days);

    int incrementLoginFails(@Param("memberAccount") String memberAccount);

    int resetLoginFails(@Param("memberAccount") String memberAccount);

    int lockAccount(@Param("memberAccount") String memberAccount);

    int unlockAccount(@Param("memberAccount") String memberAccount);
}
