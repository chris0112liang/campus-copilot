/**
 * 公共门户 Mock 数据
 *
 * @author BaSui 😎
 * @date 2025-10-25
 * @description 前端开发环境Mock数据 - 让前端不再被后端卡脖子！
 */
import { MockMethod } from 'vite-plugin-mock'
import Mock from 'mockjs'

export default [
  // ==================== 公开文件API ====================

  // 获取最新文件列表
  {
    url: '/api/public/documents/latest',
    method: 'get',
    response: ({ query }: any) => {
      const limit = query.limit || 10
      const documents = Mock.mock({
        [`list|${limit}`]: [
          {
            'id|+1': 1,
            title: '@ctitle(15, 30)',
            category: '@pick(["政策文件", "规章制度", "年度报告", "通知公告"])',
            publishDate: '@datetime("yyyy-MM-dd HH:mm:ss")',
            publisher: '@cname',
            viewCount: '@natural(100, 5000)',
            downloadCount: '@natural(10, 500)',
            fileUrl: '@url',
            fileSize: '@natural(100, 10000)',
            summary: '@cparagraph(1, 3)'
          }
        ]
      })

      return {
        code: 200,
        message: '获取成功',
        data: documents.list
      }
    }
  },

  // 分页查询公开文件
  {
    url: '/api/public/documents/page',
    method: 'get',
    response: ({ query }: any) => {
      const page = query.page || 1
      const size = query.size || 10
      const total = 156

      const documents = Mock.mock({
        [`records|${size}`]: [
          {
            'id|+1': (page - 1) * size + 1,
            title: '@ctitle(15, 30)',
            category: '@pick(["政策文件", "规章制度", "年度报告", "通知公告", "招生文件"])',
            publishDate: '@datetime("yyyy-MM-dd HH:mm:ss")',
            publisher: '@cname',
            viewCount: '@natural(100, 5000)',
            downloadCount: '@natural(10, 500)',
            fileUrl: '@url',
            fileSize: '@natural(100, 10000)',
            summary: '@cparagraph(1, 3)',
            tags: ['@cword(2, 4)', '@cword(2, 4)']
          }
        ]
      })

      return {
        code: 200,
        message: '查询成功',
        data: {
          records: documents.records,
          total,
          current: page,
          size
        }
      }
    }
  },

  // 获取文件详情
  {
    url: '/api/public/documents/:id',
    method: 'get',
    response: ({ url }: any) => {
      const id = url.match(/\/(\d+)$/)?.[1]

      return {
        code: 200,
        message: '获取成功',
        data: Mock.mock({
          id: Number(id),
          title: '@ctitle(15, 30)',
          category: '@pick(["政策文件", "规章制度", "年度报告", "通知公告"])',
          publishDate: '@datetime("yyyy-MM-dd HH:mm:ss")',
          publisher: '@cname',
          content: '@cparagraph(10, 20)',
          viewCount: '@natural(100, 5000)',
          downloadCount: '@natural(10, 500)',
          fileUrl: '@url',
          fileSize: '@natural(100, 10000)',
          tags: ['@cword(2, 4)', '@cword(2, 4)', '@cword(2, 4)'],
          attachments: [
            { name: '@ctitle(5, 10).pdf', url: '@url', size: '@natural(100, 5000)' },
            { name: '@ctitle(5, 10).docx', url: '@url', size: '@natural(100, 5000)' }
          ]
        })
      }
    }
  },

  // ==================== FAQ API ====================

  // 获取热门FAQ
  {
    url: '/api/public/faq/hot',
    method: 'get',
    response: ({ query }: any) => {
      const limit = query.limit || 10
      const faqs = Mock.mock({
        [`list|${limit}`]: [
          {
            'id|+1': 1,
            question: '@ctitle(10, 25)？',
            answer: '@cparagraph(3, 6)',
            category: '@pick(["招生咨询", "教学相关", "生活服务", "就业指导", "其他"])',
            viewCount: '@natural(500, 10000)',
            helpful: '@natural(50, 500)',
            notHelpful: '@natural(5, 50)',
            publishDate: '@datetime("yyyy-MM-dd HH:mm:ss")',
            tags: ['@cword(2, 4)', '@cword(2, 4)']
          }
        ]
      })

      return {
        code: 200,
        message: '获取成功',
        data: faqs.list
      }
    }
  },

  // 分页查询FAQ
  {
    url: '/api/public/faq/page',
    method: 'get',
    response: ({ query }: any) => {
      const page = query.page || 1
      const size = query.size || 10
      const total = 89

      const faqs = Mock.mock({
        [`records|${size}`]: [
          {
            'id|+1': (page - 1) * size + 1,
            question: '@ctitle(10, 25)？',
            answer: '@cparagraph(3, 6)',
            category: '@pick(["招生咨询", "教学相关", "生活服务", "就业指导", "其他"])',
            viewCount: '@natural(100, 5000)',
            helpful: '@natural(50, 500)',
            notHelpful: '@natural(5, 50)',
            publishDate: '@datetime("yyyy-MM-dd HH:mm:ss")',
            tags: ['@cword(2, 4)', '@cword(2, 4)']
          }
        ]
      })

      return {
        code: 200,
        message: '查询成功',
        data: {
          records: faqs.records,
          total,
          current: page,
          size
        }
      }
    }
  },

  // 获取FAQ详情
  {
    url: '/api/public/faq/:id',
    method: 'get',
    response: ({ url }: any) => {
      const id = url.match(/\/(\d+)$/)?.[1]

      return {
        code: 200,
        message: '获取成功',
        data: Mock.mock({
          id: Number(id),
          question: '@ctitle(10, 25)？',
          answer: '@cparagraph(5, 10)',
          category: '@pick(["招生咨询", "教学相关", "生活服务", "就业指导", "其他"])',
          viewCount: '@natural(500, 10000)',
          helpful: '@natural(50, 500)',
          notHelpful: '@natural(5, 50)',
          publishDate: '@datetime("yyyy-MM-dd HH:mm:ss")',
          tags: ['@cword(2, 4)', '@cword(2, 4)', '@cword(2, 4)'],
          relatedFaqs: [
            { id: '@natural(1, 100)', question: '@ctitle(10, 20)？' },
            { id: '@natural(1, 100)', question: '@ctitle(10, 20)？' },
            { id: '@natural(1, 100)', question: '@ctitle(10, 20)？' }
          ]
        })
      }
    }
  },

  // ==================== 招生信息API ====================

  // 获取招生计划列表
  {
    url: '/api/public/recruitment/plans',
    method: 'get',
    response: ({ query }: any) => {
      const page = query.page || 1
      const size = query.size || 10
      const total = 45

      const plans = Mock.mock({
        [`records|${size}`]: [
          {
            'id|+1': (page - 1) * size + 1,
            year: '@pick(["2024", "2025"])',
            major: '@ctitle(4, 8)',
            degree: '@pick(["本科", "专科", "硕士", "博士"])',
            planCount: '@natural(30, 200)',
            actualCount: '@natural(25, 190)',
            tuition: '@natural(5000, 15000)',
            duration: '@pick(["2年", "3年", "4年", "5年"])',
            description: '@cparagraph(2, 4)'
          }
        ]
      })

      return {
        code: 200,
        message: '查询成功',
        data: {
          records: plans.records,
          total,
          current: page,
          size
        }
      }
    }
  },

  // ==================== 财务公开API ====================

  // 获取财务报告列表
  {
    url: '/api/public/finance/reports',
    method: 'get',
    response: ({ query }: any) => {
      const page = query.page || 1
      const size = query.size || 10
      const total = 32

      const reports = Mock.mock({
        [`records|${size}`]: [
          {
            'id|+1': (page - 1) * size + 1,
            year: '@pick(["2022", "2023", "2024"])',
            type: '@pick(["年度预算", "年度决算", "季度报告", "专项报告"])',
            title: '@ctitle(10, 20)',
            publishDate: '@datetime("yyyy-MM-dd")',
            amount: '@natural(10000000, 100000000)',
            fileUrl: '@url',
            summary: '@cparagraph(2, 3)'
          }
        ]
      })

      return {
        code: 200,
        message: '查询成功',
        data: {
          records: reports.records,
          total,
          current: page,
          size
        }
      }
    }
  },

  // 获取收费标准
  {
    url: '/api/public/finance/fees',
    method: 'get',
    response: () => {
      const fees = Mock.mock({
        'list|15': [
          {
            'id|+1': 1,
            category: '@pick(["学费", "住宿费", "教材费", "考试费", "培训费"])',
            name: '@ctitle(4, 10)',
            amount: '@natural(500, 15000)',
            unit: '@pick(["元/年", "元/学期", "元/次"])',
            applyTo: '@pick(["全体学生", "本科生", "研究生", "留学生"])',
            effectiveDate: '@datetime("yyyy-MM-dd")',
            remark: '@cparagraph(1, 2)'
          }
        ]
      })

      return {
        code: 200,
        message: '获取成功',
        data: fees.list
      }
    }
  }
] as MockMethod[]
