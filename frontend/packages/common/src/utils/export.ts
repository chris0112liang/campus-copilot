/**
 * 数据导出工具
 *
 * @author BaSui
 * @date 2025-10-11
 * @description 提供Excel、CSV等格式的数据导出功能
 */

import * as XLSX from 'xlsx'

/**
 * 导出配置
 */
export interface ExportOptions {
  /** 文件名（不含扩展名） */
  filename?: string
  /** 表头映射（列名 -> 显示名称） */
  headers?: Record<string, string>
  /** 需要导出的列（不传则导出所有） */
  columns?: string[]
  /** 工作表名称 */
  sheetName?: string
  /** 是否自动列宽 */
  autoWidth?: boolean
}

/**
 * 导出Excel（XLSX格式）
 *
 * @param data 数据数组
 * @param options 导出配置
 * @example
 * exportExcel([
 *   { id: 1, name: '张三', age: 20 },
 *   { id: 2, name: '李四', age: 22 }
 * ], {
 *   filename: '用户列表',
 *   headers: { id: '编号', name: '姓名', age: '年龄' },
 *   columns: ['id', 'name', 'age']
 * })
 */
export function exportExcel(data: any[], options: ExportOptions = {}): void {
  const {
    filename = '导出数据',
    headers,
    columns,
    sheetName = 'Sheet1',
    autoWidth = true
  } = options

  if (!data || data.length === 0) {
    console.warn('导出数据为空')
    return
  }

  // 提取需要导出的列
  const exportData = data.map(row => {
    if (columns && columns.length > 0) {
      // 只导出指定列
      const filteredRow: any = {}
      columns.forEach(col => {
        filteredRow[col] = row[col]
      })
      return filteredRow
    }
    return row
  })

  // 处理表头映射
  let exportHeaders: string[] = []
  let exportRows: any[][] = []

  if (headers && Object.keys(headers).length > 0) {
    // 有表头映射，使用映射后的表头
    const keys = columns && columns.length > 0 ? columns : Object.keys(exportData[0])
    exportHeaders = keys.map(key => headers[key] || key)

    // 按照表头顺序提取数据
    exportRows = exportData.map(row => {
      return keys.map(key => row[key])
    })
  } else {
    // 没有表头映射，直接使用原始键名
    const keys = columns && columns.length > 0 ? columns : Object.keys(exportData[0])
    exportHeaders = keys
    exportRows = exportData.map(row => {
      return keys.map(key => row[key])
    })
  }

  // 添加表头到数据
  const sheetData = [exportHeaders, ...exportRows]

  // 创建工作表
  const worksheet = XLSX.utils.aoa_to_sheet(sheetData)

  // 自动列宽
  if (autoWidth) {
    const colWidths = exportHeaders.map((header, index) => {
      // 计算每列的最大宽度
      let maxWidth = header.length
      exportRows.forEach(row => {
        const cellValue = String(row[index] || '')
        // 中文字符占2个宽度，英文字符占1个宽度
        const cellWidth = cellValue.replace(/[\u4e00-\u9fa5]/g, 'aa').length
        if (cellWidth > maxWidth) {
          maxWidth = cellWidth
        }
      })
      return { wch: Math.min(maxWidth + 2, 50) } // 最大宽度50
    })
    worksheet['!cols'] = colWidths
  }

  // 创建工作簿
  const workbook = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(workbook, worksheet, sheetName)

  // 导出文件
  XLSX.writeFile(workbook, `${filename}.xlsx`)
}

/**
 * 导出CSV（逗号分隔值）
 *
 * @param data 数据数组
 * @param options 导出配置
 */
export function exportCSV(data: any[], options: ExportOptions = {}): void {
  const {
    filename = '导出数据',
    headers,
    columns
  } = options

  if (!data || data.length === 0) {
    console.warn('导出数据为空')
    return
  }

  // 提取需要导出的列
  const keys = columns && columns.length > 0 ? columns : Object.keys(data[0])

  // 构建CSV内容
  let csvContent = ''

  // 添加表头
  if (headers && Object.keys(headers).length > 0) {
    csvContent += keys.map(key => headers[key] || key).join(',') + '\n'
  } else {
    csvContent += keys.join(',') + '\n'
  }

  // 添加数据行
  data.forEach(row => {
    csvContent += keys.map(key => {
      const value = row[key] || ''
      // CSV中需要对包含逗号、引号、换行的值进行特殊处理
      if (String(value).includes(',') || String(value).includes('"') || String(value).includes('\n')) {
        return `"${String(value).replace(/"/g, '""')}"`
      }
      return value
    }).join(',') + '\n'
  })

  // 创建Blob并下载
  const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8;' }) // \ufeff是BOM标记，解决Excel打开CSV中文乱码
  const link = document.createElement('a')
  const url = URL.createObjectURL(blob)

  link.setAttribute('href', url)
  link.setAttribute('download', `${filename}.csv`)
  link.style.visibility = 'hidden'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
}

/**
 * 导出JSON文件
 *
 * @param data 数据
 * @param filename 文件名
 */
export function exportJSON(data: any, filename = '导出数据'): void {
  const jsonContent = JSON.stringify(data, null, 2)
  const blob = new Blob([jsonContent], { type: 'application/json' })
  const link = document.createElement('a')
  const url = URL.createObjectURL(blob)

  link.setAttribute('href', url)
  link.setAttribute('download', `${filename}.json`)
  link.style.visibility = 'hidden'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
}

/**
 * 从URL下载文件
 *
 * @param url 文件URL
 * @param filename 保存的文件名
 */
export function downloadFile(url: string, filename?: string): void {
  const link = document.createElement('a')
  link.href = url
  if (filename) {
    link.download = filename
  }
  link.style.visibility = 'hidden'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

/**
 * 从Blob下载文件
 *
 * @param blob Blob对象
 * @param filename 文件名
 */
export function downloadBlob(blob: Blob, filename: string): void {
  const url = URL.createObjectURL(blob)
  downloadFile(url, filename)
  URL.revokeObjectURL(url)
}

/**
 * 导入Excel文件
 *
 * @param file 文件对象
 * @param callback 回调函数（返回解析后的数据）
 * @example
 * importExcel(file, (data) => {
 *   console.log('导入的数据:', data)
 * })
 */
export function importExcel(file: File, callback: (data: any[]) => void): void {
  const reader = new FileReader()

  reader.onload = (e) => {
    try {
      const data = e.target?.result
      const workbook = XLSX.read(data, { type: 'binary' })

      // 读取第一个工作表
      const firstSheetName = workbook.SheetNames[0]
      const worksheet = workbook.Sheets[firstSheetName]

      // 转换为JSON格式
      const jsonData = XLSX.utils.sheet_to_json(worksheet)

      callback(jsonData)
    } catch (error) {
      console.error('Excel文件解析失败:', error)
      callback([])
    }
  }

  reader.onerror = () => {
    console.error('文件读取失败')
    callback([])
  }

  reader.readAsBinaryString(file)
}

/**
 * 生成Excel导入模板
 *
 * @param headers 表头映射
 * @param filename 文件名
 * @param sampleData 示例数据（可选）
 * @example
 * generateTemplate({
 *   username: '用户名',
 *   email: '邮箱',
 *   phone: '手机号'
 * }, '用户导入模板', [{
 *   username: 'zhangsan',
 *   email: 'zhangsan@example.com',
 *   phone: '13800138000'
 * }])
 */
export function generateTemplate(
  headers: Record<string, string>,
  filename = '导入模板',
  sampleData: any[] = []
): void {
  const keys = Object.keys(headers)
  const headerRow = keys.map(key => headers[key])

  // 构建工作表数据
  const sheetData: any[][] = [headerRow]

  // 添加示例数据
  if (sampleData && sampleData.length > 0) {
    sampleData.forEach(row => {
      sheetData.push(keys.map(key => row[key] || ''))
    })
  }

  // 创建工作表
  const worksheet = XLSX.utils.aoa_to_sheet(sheetData)

  // 设置列宽
  worksheet['!cols'] = headerRow.map(header => ({
    wch: Math.max(header.length * 2, 15)
  }))

  // 创建工作簿
  const workbook = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(workbook, worksheet, 'Sheet1')

  // 导出文件
  XLSX.writeFile(workbook, `${filename}.xlsx`)
}
