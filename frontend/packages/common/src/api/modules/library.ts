/**
 * 图书馆管理API
 *
 * @author BaSui
 * @date 2025-10-24
 * @description 图书管理、借阅、罚款、推荐、座位预约等接口（与后端library模块5个Controller完全对齐）
 */

import { get, post, put, del } from '../request'
import type { PageParams, PageResult } from '../../types'

// ==================== 类型定义 ====================

/** 图书信息 */
export interface Book {
  id: number
  isbn?: string
  bookName: string
  author?: string
  publisher?: string
  publishDate?: string
  category?: string
  categoryId?: number
  price?: number
  totalCount: number
  availableCount: number
  location?: string
  coverImage?: string
  description?: string
  status: 'AVAILABLE' | 'BORROWED' | 'RESERVED' | 'MAINTENANCE' | 'OFFLINE'
}

/** 图书创建请求 */
export interface BookCreateDTO {
  isbn?: string
  bookName: string
  author?: string
  publisher?: string
  publishDate?: string
  categoryId?: number
  price?: number
  totalCount: number
  location?: string
  description?: string
}

/** 图书更新请求 */
export interface BookUpdateDTO {
  bookName?: string
  author?: string
  publisher?: string
  categoryId?: number
  price?: number
  location?: string
  description?: string
}

/** 图书查询参数 */
export interface BookQueryDTO extends PageParams {
  keyword?: string
  categoryId?: number
  author?: string
  publisher?: string
  status?: string
}

/** 图书统计 */
export interface BookStatistics {
  totalBooks: number
  totalCategories: number
  borrowedBooks: number
  availableBooks: number
  totalBorrowCount: number
  averageBorrowDays: number
}

/** 借阅记录 */
export interface BorrowRecord {
  id: number
  bookId: number
  bookName?: string
  userId: number
  userName?: string
  borrowDate: string
  dueDate: string
  returnDate?: string
  renewCount?: number
  status: 'BORROWING' | 'RETURNED' | 'OVERDUE' | 'LOST'
}

/** 借书请求 */
export interface BorrowDTO {
  bookId: number
  userId: number
  borrowDays?: number
}

/** 还书请求 */
export interface ReturnDTO {
  borrowId: number
  returnDate?: string
  condition?: string
}

/** 借阅查询参数 */
export interface BorrowQueryDTO extends PageParams {
  userId?: number
  bookId?: number
  status?: string
  startDate?: string
  endDate?: string
}

/** 借阅统计 */
export interface BorrowStatistics {
  totalBorrows: number
  currentBorrows: number
  overdueBooks: number
  returnRate: number
  averageBorrowDays: number
}

/** 罚款信息 */
export interface Fine {
  id: number
  userId: number
  userName?: string
  borrowId: number
  fineAmount: number
  paidAmount?: number
  remainAmount?: number
  fineReason?: string
  createDate: string
  payDate?: string
  status: 'UNPAID' | 'PARTIAL' | 'PAID' | 'REDUCED'
}

/** 缴纳罚款请求 */
export interface FinePayDTO {
  payAmount: number
  payMethod: 'ALIPAY' | 'WECHAT' | 'CARD' | 'CASH'
  transactionNo?: string
}

/** 罚款查询参数 */
export interface FineQueryDTO extends PageParams {
  userId?: number
  status?: string
  startDate?: string
  endDate?: string
}

/** 罚款统计 */
export interface FineStatistics {
  totalFines: number
  unpaidFines: number
  totalAmount: number
  unpaidAmount: number
  paidAmount: number
}

/** 信用积分 */
export interface CreditScore {
  userId: number
  userName?: string
  score: number
  level: string
  violationCount: number
  overdueCount: number
  remarks?: string
}

/** 阅读报告 */
export interface ReadingReport {
  userId: number
  year: number
  totalBooks: number
  totalDays: number
  favoriteCategory?: string
  favoriteAuthor?: string
  longestBook?: string
  bookList: Array<{
    bookName: string
    author: string
    borrowDate: string
  }>
}

/** 座位预约信息 */
export interface SeatReservation {
  id: number
  userId: number
  userName?: string
  roomId: number
  roomName?: string
  seatNumber: string
  reserveDate: string
  startTime: string
  endTime: string
  checkInTime?: string
  checkOutTime?: string
  status: 'RESERVED' | 'CHECKED_IN' | 'LEFT' | 'CHECKED_OUT' | 'CANCELLED' | 'VIOLATED'
}

/** 座位预约请求 */
export interface SeatReserveDTO {
  userId: number
  roomId: number
  seatNumber: string
  reserveDate: string
  startTime: string
  endTime: string
}

/** 座位地图 */
export interface SeatMap {
  roomId: number
  roomName: string
  floor: string
  totalSeats: number
  availableSeats: number
  seats: Array<{
    seatNumber: string
    status: 'AVAILABLE' | 'RESERVED' | 'OCCUPIED' | 'MAINTENANCE'
    userId?: number
    userName?: string
    startTime?: string
    endTime?: string
  }>
}

/** 座位统计 */
export interface SeatStatistics {
  totalSeats: number
  totalReservations: number
  totalViolations: number
  occupancyRate: number
  averageUsageHours: number
  peakHours: string[]
}

// ==================== 图书管理 API (BookController) ====================

/**
 * 新书入库
 */
export function addBook(data: BookCreateDTO): Promise<number> {
  return post<number>('/api/books', data)
}

/**
 * ISBN自动录入
 */
export function addBookByISBN(isbn: string, count: number = 1): Promise<number> {
  return post<number>(`/api/books/isbn/${isbn}`, null, { params: { count } })
}

/**
 * 批量入库（Excel导入）
 */
export function batchImportBooks(file: File): Promise<Record<string, any>> {
  const formData = new FormData()
  formData.append('file', file)
  return post<Record<string, any>>('/api/books/batch', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/**
 * 更新图书信息
 */
export function updateBook(id: number, data: BookUpdateDTO): Promise<void> {
  return put<void>(`/api/books/${id}`, data)
}

/**
 * 删除图书（下架）
 */
export function deleteBook(id: number): Promise<void> {
  return del<void>(`/api/books/${id}`)
}

/**
 * 查看图书详情
 */
export function getBookById(id: number): Promise<Book> {
  return get<Book>(`/api/books/${id}`)
}

/**
 * 全文搜索图书
 */
export function searchBooks(
  keyword: string,
  pageNum: number = 1,
  pageSize: number = 10
): Promise<PageResult<Book>> {
  return get<PageResult<Book>>('/api/books/search', { keyword, pageNum, pageSize })
}

/**
 * 分类浏览
 */
export function browseByCategory(
  categoryId?: number,
  limit: number = 10
): Promise<Record<string, Book[]>> {
  return get<Record<string, Book[]>>('/api/books/categories', { categoryId, limit })
}

/**
 * 查询库存状态
 */
export function getBookStock(id: number): Promise<Record<string, any>> {
  return get<Record<string, any>>(`/api/books/${id}/stock`)
}

/**
 * 查询书架位置
 */
export function getBookLocation(id: number): Promise<string> {
  return get<string>(`/api/books/${id}/location`)
}

/**
 * 获取新书上架
 */
export function getNewBooks(days: number = 30, limit: number = 10): Promise<Book[]> {
  return get<Book[]>('/api/books/new', { days, limit })
}

/**
 * 馆藏统计
 */
export function getBookStatistics(): Promise<BookStatistics> {
  return get<BookStatistics>('/api/books/statistics')
}

/**
 * 分页查询图书
 */
export function getBookList(params: BookQueryDTO): Promise<PageResult<Book>> {
  return get<PageResult<Book>>('/api/books/page', params)
}

// ==================== 借阅管理 API (BorrowController) ====================

/**
 * 借出图书
 */
export function borrowBook(data: BorrowDTO): Promise<number> {
  return post<number>('/api/borrow', data)
}

/**
 * 归还图书
 */
export function returnBook(data: ReturnDTO): Promise<Record<string, any>> {
  return post<Record<string, any>>('/api/borrow/return', data)
}

/**
 * 续借图书
 */
export function renewBook(borrowId: number, days: number = 30): Promise<Record<string, any>> {
  return post<Record<string, any>>('/api/borrow/renew', null, { params: { borrowId, days } })
}

/**
 * 预约图书
 */
export function reserveBook(bookId: number, userId: number): Promise<number> {
  return post<number>('/api/borrow/reserve', null, { params: { bookId, userId } })
}

/**
 * 取消预约
 */
export function cancelBookReservation(id: number): Promise<void> {
  return del<void>(`/api/borrow/reserve/${id}`)
}

/**
 * 查询借阅历史记录
 */
export function getBorrowRecords(params: BorrowQueryDTO): Promise<PageResult<BorrowRecord>> {
  return get<PageResult<BorrowRecord>>('/api/borrow/records', params)
}

/**
 * 查询当前在借图书
 */
export function getCurrentBorrows(userId: number): Promise<BorrowRecord[]> {
  return get<BorrowRecord[]>('/api/borrow/current', { userId })
}

/**
 * 查询借阅详情
 */
export function getBorrowDetail(id: number): Promise<BorrowRecord> {
  return get<BorrowRecord>(`/api/borrow/${id}`)
}

/**
 * 查看图书预约队列
 */
export function getReservationQueue(bookId: number): Promise<Array<Record<string, any>>> {
  return get<Array<Record<string, any>>>(`/api/borrow/queue/${bookId}`)
}

/**
 * 获取借阅排行榜
 */
export function getBorrowRanking(
  period: string = 'MONTH',
  limit: number = 10
): Promise<Array<Record<string, any>>> {
  return get<Array<Record<string, any>>>('/api/borrow/ranking', { period, limit })
}

/**
 * 获取即将到期的借阅记录
 */
export function getDueSoonBooks(userId?: number, days: number = 7): Promise<BorrowRecord[]> {
  return get<BorrowRecord[]>('/api/borrow/due-soon', { userId, days })
}

/**
 * 获取借阅统计分析数据
 */
export function getBorrowStatistics(startDate?: string, endDate?: string): Promise<BorrowStatistics> {
  return get<BorrowStatistics>('/api/borrow/statistics', { startDate, endDate })
}

/**
 * 获取用户的借阅证信息
 */
export function getBorrowCard(userId: number): Promise<Record<string, any>> {
  return get<Record<string, any>>('/api/borrow/card', { userId })
}

/**
 * 获取图书馆的借阅规则
 */
export function getBorrowRules(): Promise<Record<string, any>> {
  return get<Record<string, any>>('/api/borrow/rules')
}

/**
 * 批量办理借书手续
 */
export function batchBorrow(borrowList: BorrowDTO[]): Promise<Record<string, any>> {
  return post<Record<string, any>>('/api/borrow/batch', borrowList)
}

// ==================== 罚款管理 API (FineController) ====================

/**
 * 分页查询罚款记录
 */
export function getFineList(params: FineQueryDTO): Promise<PageResult<Fine>> {
  return get<PageResult<Fine>>('/api/fines', params)
}

/**
 * 获取罚款详细信息
 */
export function getFineDetail(id: number): Promise<Fine> {
  return get<Fine>(`/api/fines/${id}`)
}

/**
 * 在线缴纳图书逾期罚款
 */
export function payFine(id: number, data: FinePayDTO): Promise<Record<string, any>> {
  return post<Record<string, any>>(`/api/fines/${id}/pay`, data)
}

/**
 * 获取罚款统计数据
 */
export function getFineStatistics(
  startDate?: string,
  endDate?: string,
  userId?: number
): Promise<FineStatistics> {
  return get<FineStatistics>('/api/fines/statistics', { startDate, endDate, userId })
}

/**
 * 查询未缴纳的罚款
 */
export function getOutstandingFines(userId?: number): Promise<Fine[]> {
  return get<Fine[]>('/api/fines/outstanding', { userId })
}

/**
 * 查询用户的图书馆信用积分
 */
export function getCreditScore(userId: number): Promise<CreditScore> {
  return get<CreditScore>('/api/fines/credit', { userId })
}

/**
 * 批量创建罚款记录（管理员）
 */
export function batchCreateFines(fineList: Fine[]): Promise<Record<string, any>> {
  return post<Record<string, any>>('/api/fines/batch', fineList)
}

/**
 * 减免部分或全部罚款（管理员）
 */
export function reduceFine(id: number, reduceAmount: number, reason: string): Promise<void> {
  return put<void>(`/api/fines/${id}/reduce`, null, { params: { reduceAmount, reason } })
}

/**
 * 向用户发送罚款缴纳提醒
 */
export function sendFineReminders(userId?: number, overdueDays: number = 7): Promise<number> {
  return post<number>('/api/fines/remind', null, { params: { userId, overdueDays } })
}

/**
 * 导出罚款记录Excel
 */
export function exportFines(params: FineQueryDTO): Promise<string> {
  return get<string>('/api/fines/export', params)
}

// ==================== 推荐系统 API (RecommendController) ====================

/**
 * 获取热门图书排行榜
 */
export function getHotBooks(period: string = 'MONTH', limit: number = 10): Promise<Book[]> {
  return get<Book[]>('/api/recommend/hot', { period, limit })
}

/**
 * 基于用户借阅历史的个性化图书推荐
 */
export function getPersonalRecommendations(userId: number, limit: number = 10): Promise<Book[]> {
  return get<Book[]>('/api/recommend/personal', { userId, limit })
}

/**
 * 推荐与指定图书相似的其他图书
 */
export function getSimilarBooks(bookId: number, limit: number = 10): Promise<Book[]> {
  return get<Book[]>(`/api/recommend/similar/${bookId}`, { limit })
}

/**
 * 生成用户的年度阅读报告
 */
export function getReadingReport(userId: number, year?: number): Promise<ReadingReport> {
  return get<ReadingReport>('/api/recommend/report', { userId, year })
}

/**
 * 基于AI的智能图书推荐（猜你喜欢）
 */
export function guessYouLike(userId: number, limit: number = 10): Promise<Book[]> {
  return get<Book[]>('/api/recommend/guess', { userId, limit })
}

/**
 * 推荐最新入库的图书
 */
export function getNewArrivals(
  categoryId?: number,
  days: number = 30,
  limit: number = 10
): Promise<Book[]> {
  return get<Book[]>('/api/recommend/new-arrivals', { categoryId, days, limit })
}

/**
 * 按类别推荐图书
 */
export function getRecommendationsByCategory(
  categoriesLimit: number = 5,
  booksPerCategory: number = 5
): Promise<Record<string, Book[]>> {
  return get<Record<string, Book[]>>('/api/recommend/by-category', {
    categoriesLimit,
    booksPerCategory
  })
}

/**
 * 基于喜欢的作者推荐图书
 */
export function getRecommendationsByAuthor(userId: number, limit: number = 10): Promise<Book[]> {
  return get<Book[]>('/api/recommend/by-author', { userId, limit })
}

/**
 * 分析图书借阅趋势
 */
export function getBorrowingTrends(period: string = 'MONTH'): Promise<Record<string, any>> {
  return get<Record<string, any>>('/api/recommend/trends', { period })
}

/**
 * 用户对推荐结果的反馈
 */
export function submitRecommendFeedback(
  userId: number,
  bookId: number,
  feedbackType: string,
  comment?: string
): Promise<void> {
  return post<void>('/api/recommend/feedback', null, {
    params: { userId, bookId, feedbackType, comment }
  })
}

// ==================== 座位预约 API (SeatController) ====================

/**
 * 获取阅览室的实时座位状态图
 */
export function getSeatMap(roomId?: number, floor?: string): Promise<SeatMap> {
  return get<SeatMap>('/api/seats/map', { roomId, floor })
}

/**
 * 预约阅览室座位
 */
export function reserveSeat(data: SeatReserveDTO): Promise<number> {
  return post<number>('/api/seats/reserve', data)
}

/**
 * 扫描座位二维码进行签到
 */
export function checkInSeat(reservationId: number, qrCode: string): Promise<Record<string, any>> {
  return post<Record<string, any>>('/api/seats/checkin', null, {
    params: { reservationId, qrCode }
  })
}

/**
 * 离开座位时签退
 */
export function checkOutSeat(reservationId: number): Promise<Record<string, any>> {
  return post<Record<string, any>>('/api/seats/checkout', null, { params: { reservationId } })
}

/**
 * 临时离开座位（保留预约）
 */
export function temporaryLeave(
  reservationId: number,
  minutes: number = 30
): Promise<Record<string, any>> {
  return post<Record<string, any>>('/api/seats/leave', null, {
    params: { reservationId, minutes }
  })
}

/**
 * 取消座位预约
 */
export function cancelSeatReservation(id: number, reason?: string): Promise<void> {
  return del<void>(`/api/seats/reserve/${id}`, { params: { reason } })
}

/**
 * 查询我的座位预约记录
 */
export function getMySeatReservations(userId: number, status?: string): Promise<SeatReservation[]> {
  return get<SeatReservation[]>('/api/seats/my-reservations', { userId, status })
}

/**
 * 查询座位使用历史记录
 */
export function getSeatHistory(
  userId: number,
  pageNum: number = 1,
  pageSize: number = 10
): Promise<PageResult<SeatReservation>> {
  return get<PageResult<SeatReservation>>('/api/seats/history', { userId, pageNum, pageSize })
}

/**
 * 查询用户的违约记录
 */
export function getSeatViolations(userId: number): Promise<Array<Record<string, any>>> {
  return get<Array<Record<string, any>>>('/api/seats/violations', { userId })
}

/**
 * 查询座位预约黑名单
 */
export function getSeatBlacklist(
  pageNum: number = 1,
  pageSize: number = 10
): Promise<PageResult<Record<string, any>>> {
  return get<PageResult<Record<string, any>>>('/api/seats/blacklist', { pageNum, pageSize })
}

/**
 * 获取座位使用统计数据
 */
export function getSeatStatistics(roomId?: number, date?: string): Promise<SeatStatistics> {
  return get<SeatStatistics>('/api/seats/statistics', { roomId, date })
}

/**
 * 获取所有阅览室信息
 */
export function getRooms(status?: string): Promise<Array<Record<string, any>>> {
  return get<Array<Record<string, any>>>('/api/seats/rooms', { status })
}

/**
 * 系统自动推荐并预约座位
 */
export function quickReserve(
  userId: number,
  roomId: number | undefined,
  date: string,
  startTime: string,
  endTime: string
): Promise<number> {
  return post<number>('/api/seats/quick-reserve', null, {
    params: { userId, roomId, date, startTime, endTime }
  })
}
