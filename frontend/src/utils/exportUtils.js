import * as XLSX from 'xlsx';

/**
 * 导出Excel文件的通用工具函数
 * @param {*} data - 要导出的数据数组
 * @param {*} filename - 文件名
 */
export const exportExcel = (data, filename) => {
  // 创建工作簿
  const wb = XLSX.utils.book_new();

  // 将数据转换为工作表
  const ws = XLSX.utils.json_to_sheet(data);

  // 将工作表添加到工作簿
  XLSX.utils.book_append_sheet(wb, ws, 'Sheet1');

  // 导出文件
  XLSX.writeFile(wb, filename);
};
