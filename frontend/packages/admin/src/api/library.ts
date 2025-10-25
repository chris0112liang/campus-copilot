/**
 * 图书馆管理API
 * 
 * @author BaSui  
 * @date 2024-01-15
 */

import { http } from '@smart-campus/common'

// ========== 图书管理 ==========

export interface Book {
  id: number
  isbn: string
  title: string
  author: string
  publisher: string
  publishDate: string
  category: string
  location: string
  totalCount: number
  availableCount: number
  price: number
  coverUrl?: string
  description?: string
  status: number
  createTime: string
}

export interface BookQuery {
  title?: string
  author?: string
  isbn?: string
  category?: string
  status?: number
  pageNum?: number
  pageSize?: number
}

export const getBookList = (params: BookQuery) => {
  return http.get<{ list: Book[], total: number }>('/api/library/books', { params })
}

export const getBookById = (id: number) => {
  return http.get<Book>(`/api/library/books/${id}`)
}

export const createBook = (data: Partial<Book>) => {
  return http.post('/api/library/books', data)
}

export const updateBook = (id: number, data: Partial<Book>) => {
  return http.put(`/api/library/books/${id}`, data)
}

export const deleteBook = (id: number) => {
  return http.delete(`/api/library/books/${id}`)
}

// ========== 借阅管理 ==========

export interface BorrowRecord {
  id: number
  userId: number
  userName: string
  studentNo: string
  bookId: number
  bookTitle: string
  bookIsbn: string
  borrowDate: string
  dueDate: string
  returnDate?: string
  status: number // 0-借阅中 1-已归还 2-已逾期 3-已续借
  renewCount: number
  fine?: number
  createTime: string
}

export interface BorrowQuery {
  userId?: number
  userName?: string
  studentNo?: string
  bookTitle?: string
  status?: number
  borrowDateStart?: string
  borrowDateEnd?: string
  pageNum?: number
  pageSize?: number
}

export const getBorrowList = (params: BorrowQuery) => {
  return http.get<{ list: BorrowRecord[], total: number }>('/api/library/borrows', { params })
}

export const borrowBook = (data: { userId: number, bookId: number, days: number }) => {
  return http.post('/api/library/borrows', data)
}

export const returnBook = (id: number) => {
  return http.put(`/api/library/borrows/${id}/return`)
}

export const renewBook = (id: number, days: number) => {
  return http.put(`/api/library/borrows/${id}/renew`, { days })
}

// ========== 座位预约 ==========

export interface Seat {
  id: number
  area: string
  floor: number
  seatNo: string
  status: number // 0-可用 1-已预约 2-使用中 3-维护中
  hasSocket: boolean
  hasNetwork: boolean
  nearWindow: boolean
  description?: string
}

export interface SeatReservation {
  id: number
  userId: number
  userName: string
  studentNo: string
  seatId: number
  seatNo: string
  area: string
  startTime: string
  endTime: string
  status: number // 0-已预约 1-使用中 2-已完成 3-已取消 4-已违约
  checkInTime?: string
  checkOutTime?: string
  createTime: string
}

export const getSeatList = (params: { area?: string, floor?: number, status?: number }) => {
  return http.get<Seat[]>('/api/library/seats', { params })
}

export const getSeatReservations = (params: { 
  userId?: number,
  date?: string,
  status?: number,
  pageNum?: number,
  pageSize?: number 
}) => {
  return http.get<{ list: SeatReservation[], total: number }>('/api/library/seat-reservations', { params })
}

export const createSeatReservation = (data: {
  userId: number,
  seatId: number,
  startTime: string,
  endTime: string
}) => {
  return http.post('/api/library/seat-reservations', data)
}

export const cancelSeatReservation = (id: number) => {
  return http.put(`/api/library/seat-reservations/${id}/cancel`)
}

export const checkInSeat = (id: number) => {
  return http.put(`/api/library/seat-reservations/${id}/check-in`)
}

// ========== 罚款管理 ==========

export interface Fine {
  id: number
  userId: number
  userName: string
  studentNo: string
  borrowId?: number
  type: number // 1-逾期罚款 2-损坏罚款 3-丢失罚款
  amount: number
  status: number // 0-未缴纳 1-已缴纳
  reason: string
  payTime?: string
  createTime: string
}

export const getFineList = (params: {
  userId?: number,
  status?: number,
  type?: number,
  pageNum?: number,
  pageSize?: number
}) => {
  return http.get<{ list: Fine[], total: number }>('/api/library/fines', { params })
}

export const payFine = (id: number) => {
  return http.put(`/api/library/fines/${id}/pay`)
}

// ========== 智能推荐 ==========

export interface BookRecommendation {
  id: number
  bookId: number
  title: string
  author: string
  coverUrl?: string
  score: number
  reason: string
}

export const getBookRecommendations = (userId: number) => {
  return http.get<BookRecommendation[]>(`/api/library/recommendations/${userId}`)
}

// ========== 统计分析 ==========

export const getLibraryStatistics = () => {
  return http.get<{
    totalBooks: number
    totalBorrows: number
    currentBorrows: number
    overdueBorrows: number
    totalSeats: number
    availableSeats: number
    todayReservations: number
    unpaidFines: number
  }>('/api/library/statistics')
}
