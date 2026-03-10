// Excel导出工具函数
import * as XLSX from 'xlsx';

/**
 * 导出Excel文件，带自定义表头
 * @param {*} data - 要导出的数据数组
 * @param {*} fileName - 文件名
 * @param {*} headers - 表头映射对象
 * @param {*} sheetName - 工作表名称
 * @param {*} dateRange - 日期范围（可选）
 */
export const exportExcelWithHeaders = (
  data,
  fileName,
  headers,
  sheetName = 'Sheet1',
  dateRange = null,
) => {
  // 如果提供了日期范围，则过滤数据
  let filteredData = data;
  if (dateRange && dateRange.startDate && dateRange.endDate) {
    const startDate = new Date(dateRange.startDate);
    const endDate = new Date(dateRange.endDate);
    // 设置为当天结束时间
    endDate.setHours(23, 59, 59, 999);

    filteredData = data.filter((item) => {
      const itemDate = new Date(
        item.createTime ||
          item.applyDate ||
          item.approvalDate ||
          item.updateTime ||
          item.create_time,
      );
      return itemDate >= startDate && itemDate <= endDate;
    });
  }

  // 创建表头映射后的数据
  const mappedData = filteredData.map((item) => {
    const mappedItem = {};
    for (const [key, header] of Object.entries(headers)) {
      mappedItem[header] = item[key];
    }
    return mappedItem;
  });

  // 创建工作簿
  const wb = XLSX.utils.book_new();

  // 将数据转换为工作表
  const ws = XLSX.utils.json_to_sheet(mappedData);

  // 将工作表添加到工作簿
  XLSX.utils.book_append_sheet(wb, ws, sheetName);

  // 生成文件名（如果提供了日期范围）
  let finalFileName = `${fileName}.xlsx`;
  if (dateRange && dateRange.startDate && dateRange.endDate) {
    const start = new Date(dateRange.startDate).toISOString().split('T')[0];
    const end = new Date(dateRange.endDate).toISOString().split('T')[0];
    finalFileName = `${fileName}_${start}_to_${end}.xlsx`;
  }

  // 导出文件
  XLSX.writeFile(wb, finalFileName);
};

/**
 * 导出Excel文件的基础函数
 * @param {*} data - 要导出的数据数组
 * @param {*} fileName - 文件名
 */
export const exportExcel = (data, fileName) => {
  // 创建工作簿
  const wb = XLSX.utils.book_new();

  // 将数据转换为工作表
  const ws = XLSX.utils.json_to_sheet(data);

  // 将工作表添加到工作簿
  XLSX.utils.book_append_sheet(wb, ws, 'Sheet1');

  // 导出文件
  XLSX.writeFile(wb, `${fileName}.xlsx`);
};
