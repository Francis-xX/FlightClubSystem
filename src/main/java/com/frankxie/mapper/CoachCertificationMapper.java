package com.frankxie.mapper;

import com.frankxie.pojo.CoachCertification;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
@Repository
public interface CoachCertificationMapper {

    @Insert("INSERT INTO coach_certification (employee_account, certification_name, certification_type, " +
            "certification_number, issue_date, expiry_date, issuing_organization, certificate_url, coach_level) " +
            "VALUES (#{employeeAccount}, #{certificationName}, #{certificationType}, #{certificationNumber}, " +
            "#{issueDate}, #{expiryDate}, #{issuingOrganization}, #{certificateUrl}, #{coachLevel})")
    @Options(useGeneratedKeys = true, keyProperty = "certificationId")
    Integer insertCertification(CoachCertification certification);

    @Select("SELECT cc.*, e.employee_name, e.staff, " +
            "DATEDIFF(cc.expiry_date, CURDATE()) AS days_remaining, " +
            "CASE " +
            "WHEN cc.expiry_date IS NULL THEN '未设置' " +
            "WHEN DATEDIFF(cc.expiry_date, CURDATE()) < 0 THEN '已过期' " +
            "WHEN DATEDIFF(cc.expiry_date, CURDATE()) <= 30 THEN '即将过期' " +
            "ELSE '有效' END AS expiry_status " +
            "FROM coach_certification cc " +
            "LEFT JOIN employee e ON cc.employee_account = e.employee_account " +
            "ORDER BY CASE cc.review_status WHEN '待审核' THEN 0 WHEN '已拒绝' THEN 1 ELSE 2 END, " +
            "CASE WHEN cc.expiry_date IS NULL THEN 1 ELSE 0 END, cc.expiry_date ASC, cc.created_at DESC")
    List<CoachCertification> findAll();

    @Select("SELECT cc.*, e.employee_name, e.staff, " +
            "DATEDIFF(cc.expiry_date, CURDATE()) AS days_remaining, " +
            "CASE " +
            "WHEN cc.expiry_date IS NULL THEN '未设置' " +
            "WHEN DATEDIFF(cc.expiry_date, CURDATE()) < 0 THEN '已过期' " +
            "WHEN DATEDIFF(cc.expiry_date, CURDATE()) <= 30 THEN '即将过期' " +
            "ELSE '有效' END AS expiry_status " +
            "FROM coach_certification cc " +
            "LEFT JOIN employee e ON cc.employee_account = e.employee_account " +
            "WHERE cc.employee_account = #{employeeAccount} ORDER BY cc.created_at DESC")
    List<CoachCertification> findByEmployeeAccount(Integer employeeAccount);

    @Select("SELECT cc.*, e.employee_name, e.staff, " +
            "DATEDIFF(cc.expiry_date, CURDATE()) AS days_remaining, " +
            "CASE " +
            "WHEN cc.expiry_date IS NULL THEN '未设置' " +
            "WHEN DATEDIFF(cc.expiry_date, CURDATE()) < 0 THEN '已过期' " +
            "WHEN DATEDIFF(cc.expiry_date, CURDATE()) <= 30 THEN '即将过期' " +
            "ELSE '有效' END AS expiry_status " +
            "FROM coach_certification cc " +
            "LEFT JOIN employee e ON cc.employee_account = e.employee_account " +
            "WHERE cc.review_status = #{reviewStatus} ORDER BY cc.created_at DESC")
    List<CoachCertification> findByReviewStatus(String reviewStatus);

    @Select("SELECT cc.*, e.employee_name, e.staff, " +
            "DATEDIFF(cc.expiry_date, CURDATE()) AS days_remaining, " +
            "CASE " +
            "WHEN cc.expiry_date IS NULL THEN '未设置' " +
            "WHEN DATEDIFF(cc.expiry_date, CURDATE()) < 0 THEN '已过期' " +
            "WHEN DATEDIFF(cc.expiry_date, CURDATE()) <= 30 THEN '即将过期' " +
            "ELSE '有效' END AS expiry_status " +
            "FROM coach_certification cc " +
            "LEFT JOIN employee e ON cc.employee_account = e.employee_account " +
            "WHERE cc.review_status = '待审核' ORDER BY cc.created_at DESC")
    List<CoachCertification> findPendingCertifications();

    @Select("SELECT cc.*, e.employee_name, e.staff, " +
            "DATEDIFF(cc.expiry_date, CURDATE()) AS days_remaining, " +
            "CASE " +
            "WHEN cc.expiry_date IS NULL THEN '未设置' " +
            "WHEN DATEDIFF(cc.expiry_date, CURDATE()) < 0 THEN '已过期' " +
            "WHEN DATEDIFF(cc.expiry_date, CURDATE()) <= 30 THEN '即将过期' " +
            "ELSE '有效' END AS expiry_status " +
            "FROM coach_certification cc " +
            "LEFT JOIN employee e ON cc.employee_account = e.employee_account " +
            "WHERE cc.certification_id = #{certificationId}")
    CoachCertification findById(Integer certificationId);

    @Update("UPDATE coach_certification SET certification_name = #{certificationName}, " +
            "certification_type = #{certificationType}, certification_number = #{certificationNumber}, " +
            "issue_date = #{issueDate}, expiry_date = #{expiryDate}, issuing_organization = #{issuingOrganization}, " +
            "certificate_url = #{certificateUrl}, coach_level = #{coachLevel}, updated_at = NOW() " +
            "WHERE certification_id = #{certificationId}")
    Integer updateCertification(CoachCertification certification);

    @Update("UPDATE coach_certification SET review_status = #{reviewStatus}, reviewer_account = #{reviewerAccount}, " +
            "review_time = NOW(), review_remarks = #{reviewRemarks}, updated_at = NOW() " +
            "WHERE certification_id = #{certificationId}")
    Integer reviewCertification(@Param("certificationId") Integer certificationId,
                                @Param("reviewStatus") String reviewStatus,
                                @Param("reviewerAccount") String reviewerAccount,
                                @Param("reviewRemarks") String reviewRemarks);

    @Delete("DELETE FROM coach_certification WHERE certification_id = #{certificationId}")
    Integer deleteCertification(Integer certificationId);

    @Select("SELECT cc.*, e.employee_name, e.staff, " +
            "DATEDIFF(cc.expiry_date, CURDATE()) AS days_remaining, " +
            "CASE " +
            "WHEN DATEDIFF(cc.expiry_date, CURDATE()) < 0 THEN '已过期' " +
            "WHEN DATEDIFF(cc.expiry_date, CURDATE()) <= 30 THEN '即将过期' " +
            "ELSE '有效' END AS expiry_status " +
            "FROM coach_certification cc " +
            "JOIN employee e ON cc.employee_account = e.employee_account " +
            "WHERE cc.review_status = '已通过' AND cc.expiry_date IS NOT NULL AND DATEDIFF(cc.expiry_date, CURDATE()) BETWEEN 0 AND 30 " +
            "ORDER BY cc.expiry_date ASC")
    List<CoachCertification> findExpiringCertifications();

    @Select("SELECT cc.*, e.employee_name, e.staff, " +
            "DATEDIFF(cc.expiry_date, CURDATE()) AS days_remaining, " +
            "'已过期' AS expiry_status " +
            "FROM coach_certification cc " +
            "JOIN employee e ON cc.employee_account = e.employee_account " +
            "WHERE cc.review_status = '已通过' AND cc.expiry_date IS NOT NULL AND DATEDIFF(cc.expiry_date, CURDATE()) < 0 " +
            "ORDER BY cc.expiry_date ASC")
    List<CoachCertification> findExpiredCertifications();
}
