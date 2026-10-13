package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ReportMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.util.StringUtil;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ReportServiceImpl implements ReportService {


    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
@Autowired
private WorkspaceService workspaceService;


    @Override
    public TurnoverReportVO TurnoverReport(LocalDate begin, LocalDate end) {

        List<Double> turnoverList = new ArrayList<>();
        List<LocalDate> dateList = dateMethod(begin, end);

        for (LocalDate date : dateList) {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            Map map = new HashMap();
            map.put("beginTime", beginTime);
            map.put("endTime", endTime);
            map.put("status", Orders.COMPLETED);
            Double turnover = orderMapper.sumByMap(map);
            turnover = turnover == null ? 0.0 : turnover;
            turnoverList.add(turnover);
        }

        return TurnoverReportVO.builder().dateList(StringUtils.join(dateList, ",")).turnoverList(StringUtils.join(turnoverList, ",")).build();
    }

    @Override
    public UserReportVO userStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = dateMethod(begin, end);
        String dateResult = StringUtils.join(dateList, ",");
        List<Integer> newUserList = new ArrayList<>();
        List<Integer> totalUserList = new ArrayList<>();
//统计新增用户数列表，以逗号分隔newUserList
        for (LocalDate date : dateList) {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);  // ✅ MAX

            Map map = new HashMap();
            map.put("endTime", endTime);
            // 第一次：只有 end → 累计总量
            Integer totalUser = userMapper.countUser(map);
            totalUserList.add(totalUser == null ? 0 : totalUser);

            // 再加 begin → 当天新增
            map.put("beginTime", beginTime);
            Integer newUser = userMapper.countUser(map);
            newUserList.add(newUser == null ? 0 : newUser);
        }


        //统计总用户量列表totalUserList
        return UserReportVO.builder()
                .dateList(dateResult)
                .newUserList(StringUtils
                        .join(newUserList, ","))
                .totalUserList(StringUtils.join(totalUserList, ","))
                .build();
    }

    @Override
    public OrderReportVO ordersStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = dateMethod(begin, end);
        String dateResult = StringUtils.join(dateList, ",");
        //创建每日订单总数
        List<Integer> orderCountList = new ArrayList<>();
        //创建每日有效订单数
        List<Integer> validOrderCountList = new ArrayList<>();
        //订单总数
        Integer totalOrderCount = 0;
        //有效订单数
        Integer validOrderCount = 0;
        //订单完成率
        Double orderCompletionRate = 0.0;


        for (LocalDate date : dateList) {
            //先算出每日订单总数 在算出每日有效订单数
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            //当日订单总数
            Integer orderTodayCOunt = getOrderCount(beginTime, endTime, null);
            orderCountList.add(orderTodayCOunt);
            //当日有效订单总数
            Integer orderTodayCompletedCOunt = getOrderCount(beginTime, endTime, Orders.COMPLETED);
            validOrderCountList.add(orderTodayCompletedCOunt);
        }

        totalOrderCount = orderCountList.stream().reduce(Integer::sum).get();
        validOrderCount = validOrderCountList.stream().reduce(Integer::sum).get();

        if (totalOrderCount != 0) {
            orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount;
        }


        return OrderReportVO
                .builder()
                .dateList(StringUtils.join(dateList, ","))
                .orderCountList(StringUtils.join(orderCountList, ","))
                .validOrderCountList(StringUtils.join(validOrderCountList, ","))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    @Override
    public SalesTop10ReportVO top(LocalDate begin, LocalDate end) {
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);
        Map map = new HashMap();
        map.put("beginTime", beginTime);
        map.put("endTime", endTime);
        //计算排行前十
        List<GoodsSalesDTO> list = orderMapper.getSalesTop10(map);


        String nameList = list.stream().map(GoodsSalesDTO::getName).collect(Collectors.joining(","));
        String numberList = list.stream().map(g -> g.getNumber().toString()).collect(Collectors.joining(","));


        return SalesTop10ReportVO.builder()
                .nameList(nameList)
                .numberList(numberList)
                .build();
    }



    public Integer getOrderCount(LocalDateTime beginTime, LocalDateTime endTime, Integer status) {
        Map map = new HashMap();
        map.put("beginTime", beginTime);
        map.put("endTime", endTime);
        map.put("status", status);
        return orderMapper.getTotalOrderCount(map);

    }
//excel文件导出
    @Override
    public void export(HttpServletResponse response) {
        LocalDate date = LocalDate.now();
        LocalDate begin = date.minusDays(30);
        LocalDate end = date.minusDays(1);
        BusinessDataVO businessData = workspaceService.getBusinessData(LocalDateTime.of(begin,LocalTime.MIN), LocalDateTime.of(end,LocalTime.MAX));
        InputStream in = this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");
        try {
            XSSFWorkbook excel=new XSSFWorkbook(in);
            XSSFSheet sheet= excel.getSheetAt(0);
            //填充表头
            sheet.getRow(1).getCell(1).setCellValue("时间："+begin+"到"+end);

            //填充概览数据
            XSSFRow row = sheet.getRow(3);
          //营业额
            row.getCell(2).setCellValue(businessData.getTurnover() );
            row.getCell(4).setCellValue(businessData.getOrderCompletionRate() );
            row.getCell(6).setCellValue(businessData.getNewUsers());

             row = sheet.getRow(4);
            row.getCell(2).setCellValue(businessData.getValidOrderCount() );
            row.getCell(4).setCellValue(businessData.getUnitPrice());
            //明细数据


            for (int i = 0; i < 30; i++) {
                LocalDate date1=begin.plusDays(i);
                BusinessDataVO businessData1 = workspaceService.getBusinessData(LocalDateTime.of(date1, LocalTime.MIN), LocalDateTime.of(date1, LocalTime.MAX));
                XSSFRow row1 = sheet.getRow(7 + i);
                row1.getCell(1).setCellValue(date1.toString());
                row1.getCell(2).setCellValue(businessData1.getTurnover() );
                row1.getCell(3).setCellValue(businessData1.getValidOrderCount());
                row1.getCell(4).setCellValue(businessData1.getOrderCompletionRate());
                row1.getCell(5).setCellValue(businessData1.getUnitPrice());
                row1.getCell(6).setCellValue(businessData1.getNewUsers());

            }
            ServletOutputStream out  = response.getOutputStream();
            excel.write(out);




out.close();
excel.close();
        } catch ( Exception e) {
            throw new RuntimeException(e);
        }


    }
    //抽取公共方法
    public List<LocalDate> dateMethod(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();

        dateList.add(begin);
        while (begin.isBefore(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }
        return dateList;
    }
}
