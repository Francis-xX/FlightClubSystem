package com.frankxie.mapper;

import com.frankxie.pojo.FitnessRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FitnessRecordMapper {

    /** 插入一条健身记录 */
    @Insert("INSERT INTO member_fitness_record " +
            "(member_account, record_date, weight, body_fat_rate, muscle_mass, bmi, " +
            " chest_circumference, waist_circumference, hip_circumference, notes) " +
            "VALUES (#{memberAccount}, #{recordDate}, #{weight}, #{bodyFatRate}, #{muscleMass}, #{bmi}, " +
            "        #{chestCircumference}, #{waistCircumference}, #{hipCircumference}, #{notes})")
    @Options(useGeneratedKeys = true, keyProperty = "recordId")
    int insert(FitnessRecord record);

    /** 更新健身记录 */
    @Update("UPDATE member_fitness_record SET " +
            "record_date=#{recordDate}, weight=#{weight}, body_fat_rate=#{bodyFatRate}, " +
            "muscle_mass=#{muscleMass}, bmi=#{bmi}, " +
            "chest_circumference=#{chestCircumference}, waist_circumference=#{waistCircumference}, " +
            "hip_circumference=#{hipCircumference}, notes=#{notes} " +
            "WHERE record_id=#{recordId}")
    int update(FitnessRecord record);

    /** 删除记录 */
    @Delete("DELETE FROM member_fitness_record WHERE record_id=#{recordId}")
    int deleteById(Integer recordId);

    /** 查询会员所有健身记录（按日期升序） */
    @Select("SELECT r.record_id, r.member_account, r.record_date, r.weight, r.body_fat_rate, " +
            "r.muscle_mass, r.bmi, r.chest_circumference, r.waist_circumference, r.hip_circumference, " +
            "r.notes, r.created_at, r.updated_at, m.member_name " +
            "FROM member_fitness_record r " +
            "LEFT JOIN member m ON r.member_account = m.member_account " +
            "WHERE r.member_account=#{memberAccount} " +
            "ORDER BY r.record_date ASC")
    @Results(id = "fitnessResultMap", value = {
            @Result(property = "recordId",           column = "record_id"),
            @Result(property = "memberAccount",      column = "member_account"),
            @Result(property = "recordDate",         column = "record_date"),
            @Result(property = "weight",             column = "weight"),
            @Result(property = "bodyFatRate",        column = "body_fat_rate"),
            @Result(property = "muscleMass",         column = "muscle_mass"),
            @Result(property = "bmi",                column = "bmi"),
            @Result(property = "chestCircumference", column = "chest_circumference"),
            @Result(property = "waistCircumference", column = "waist_circumference"),
            @Result(property = "hipCircumference",   column = "hip_circumference"),
            @Result(property = "notes",              column = "notes"),
            @Result(property = "createdAt",          column = "created_at"),
            @Result(property = "updatedAt",          column = "updated_at"),
            @Result(property = "memberName",         column = "member_name")
    })
    List<FitnessRecord> findByMemberAccount(String memberAccount);

    /** 根据ID查询 */
    @Select("SELECT r.record_id, r.member_account, r.record_date, r.weight, r.body_fat_rate, " +
            "r.muscle_mass, r.bmi, r.chest_circumference, r.waist_circumference, r.hip_circumference, " +
            "r.notes, r.created_at, r.updated_at, m.member_name " +
            "FROM member_fitness_record r " +
            "LEFT JOIN member m ON r.member_account = m.member_account " +
            "WHERE r.record_id=#{recordId}")
    @ResultMap("fitnessResultMap")
    FitnessRecord findById(Integer recordId);

    /** 查询所有会员最新一条健身记录（管理端用） */
    @Select("SELECT r.record_id, r.member_account, r.record_date, r.weight, r.body_fat_rate, " +
            "r.muscle_mass, r.bmi, r.chest_circumference, r.waist_circumference, r.hip_circumference, " +
            "r.notes, r.created_at, r.updated_at, m.member_name " +
            "FROM member_fitness_record r " +
            "INNER JOIN (SELECT member_account, MAX(record_date) AS max_date FROM member_fitness_record GROUP BY member_account) latest " +
            "ON r.member_account = latest.member_account AND r.record_date = latest.max_date " +
            "LEFT JOIN member m ON r.member_account = m.member_account " +
            "ORDER BY r.record_date DESC")
    @ResultMap("fitnessResultMap")
    List<FitnessRecord> findLatestRecordOfAllMembers();
}
