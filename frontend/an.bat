 @echo off
  echo ========================================
  echo BaSui的依赖安装脚本
  echo ========================================

  echo.
  echo [1/6] 安装 ECharts 图表库...
  call pnpm add echarts

  echo.
  echo [2/6] 安装 Excel 导出依赖...
  call pnpm add xlsx file-saver

  echo.
  echo [3/6] 安装类型定义...
  call pnpm add -D @types/file-saver

  echo.
  echo [4/6] 安装 PDF 导出依赖...
  call pnpm add html2canvas jspdf

  echo.
  echo [5/6] 安装国际化依赖...
  call pnpm add vue-i18n@9

  echo.
  echo [6/6] 安装虚拟滚动依赖...
  call pnpm add vue-virtual-scroller

  echo.
  echo ========================================
  echo 所有依赖安装完成！
  echo ========================================
  pause