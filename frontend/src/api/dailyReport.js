import request from '@/api/request';

// 获取每日报告
export function getDailyReport(date) {
  return request({
    url: '/daily-report/daily',
    method: 'get',
    params: {
      date: date,
    },
  });
}

// 获取周报（周期报告）
export function getWeeklyReport(startDate, endDate) {
  return request({
    url: '/daily-report/weekly',
    method: 'get',
    params: {
      startDate,
      endDate,
    },
  });
}

// 获取日期范围内的报告
export function getDailyReportRange(startDate, endDate) {
  return request({
    url: '/daily-report/range',
    method: 'get',
    params: {
      startDate,
      endDate,
    },
  });
}
