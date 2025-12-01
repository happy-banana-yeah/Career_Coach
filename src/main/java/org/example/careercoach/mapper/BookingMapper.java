package org.example.careercoach.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.careercoach.model.Booking;
import org.example.careercoach.model.BookingStatus;

import java.util.List;

/**
 * 预约数据访问接口
 */
@Mapper
public interface BookingMapper {

    /**
     * 插入预约记录
     */
    int insertBooking(Booking booking);

    /**
     * 根据Cal.com预约ID查询预约记录(用于幂等性检查)
     */
    Booking findByCalBookingId(@Param("calBookingId") String calBookingId);

    /**
     * 根据用户ID查询预约列表(按时间倒序)
     */
    List<Booking> findByUserId(@Param("userId") String userId);

    /**
     * 根据预约ID查询预约记录
     */
    Booking findById(@Param("id") Long id);

    /**
     * 更新预约状态
     */
    int updateStatus(@Param("calBookingId") String calBookingId, @Param("status") BookingStatus status);
}
