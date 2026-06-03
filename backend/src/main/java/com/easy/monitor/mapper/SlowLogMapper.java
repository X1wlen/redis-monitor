package com.easy.monitor.mapper;

import com.easy.monitor.entity.SlowLog;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface SlowLogMapper {

    @Insert("INSERT INTO slow_log(path, method, duration, threshold) VALUES(#{path}, #{method}, #{duration}, #{threshold})")
    void insert(SlowLog log);

    @Select("SELECT * FROM slow_log ORDER BY create_time DESC LIMIT 10")
    List<SlowLog> findTop10();

    @Select("SELECT * FROM slow_log WHERE id = #{id}")
    SlowLog findById(Long id);

    @Select("SELECT * FROM slow_log ORDER BY create_time DESC LIMIT 1")
    SlowLog findLatest();

    @Select("""
            <script>
            SELECT * FROM slow_log
            <where>
                <if test="path != null and path != ''">
                    AND path LIKE CONCAT('%', #{path}, '%')
                </if>
                <if test="startTime != null">
                    AND create_time &gt;= #{startTime}
                </if>
                <if test="endTime != null">
                    AND create_time &lt;= #{endTime}
                </if>
            </where>
            ORDER BY create_time DESC
            LIMIT #{limit}
            </script>
            """)
    List<SlowLog> findByCondition(@Param("path") String path,
                                  @Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime,
                                  @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM slow_log")
    long countAll();

    @Select("SELECT COALESCE(AVG(duration), 0) FROM slow_log")
    double avgDuration();

    @Select("SELECT COUNT(*) FROM slow_log WHERE create_time >= #{since}")
    long countSince(@Param("since") LocalDateTime since);
}
