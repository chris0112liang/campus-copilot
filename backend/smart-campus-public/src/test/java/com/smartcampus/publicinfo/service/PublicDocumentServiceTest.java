package com.smartcampus.publicinfo.service;

import com.smartcampus.publicinfo.entity.PublicDocument;
import com.smartcampus.publicinfo.mapper.PublicDocumentMapper;
import com.smartcampus.publicinfo.service.impl.PublicDocumentServiceImpl;
import com.smartcampus.publicinfo.vo.PublicDocumentVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 公开文件服务测试
 * 
 * @author BaSui
 * @date 2025-10-17
 */
@ExtendWith(MockitoExtension.class)
class PublicDocumentServiceTest {

    @Mock
    private PublicDocumentMapper publicDocumentMapper;

    @InjectMocks
    private PublicDocumentServiceImpl publicDocumentService;

    private PublicDocument document;

    @BeforeEach
    public void setUp() {
        document = new PublicDocument();
        document.setId(1L);
        document.setTitle("2025年招生简章");
        document.setCategory("政策文件");
        document.setSummary("2025年度本科招生简章");
        document.setFileUrl("/files/2025_zhaosheng.pdf");
        document.setFileName("2025招生简章.pdf");
        document.setFileSize(2048000L);
        document.setFileType("PDF");
        document.setPublishDate(LocalDate.of(2025, 1, 1));
        document.setPublishYear(2025);
        document.setPublishDept("招生办");
        document.setViews(100);
        document.setDownloads(50);
        document.setIsTop(false);
        document.setStatus("published");
    }

    @Test
    void testGetPublicById_Success() {
        // Given
        when(publicDocumentMapper.selectById(1L)).thenReturn(document);

        // When
        PublicDocumentVO result = publicDocumentService.getPublicById(1L);

        // Then
        assertNotNull(result);
        assertEquals("2025年招生简章", result.getTitle());
        assertEquals("政策文件", result.getCategory());
        verify(publicDocumentMapper, times(1)).selectById(1L);
    }

    @Test
    void testIncrementViews() {
        // Given
        when(publicDocumentMapper.incrementViews(1L)).thenReturn(1);

        // When
        publicDocumentService.incrementViews(1L);

        // Then
        verify(publicDocumentMapper, times(1)).incrementViews(1L);
    }

    @Test
    void testIncrementDownloads() {
        // Given
        when(publicDocumentMapper.incrementDownloads(1L)).thenReturn(1);

        // When
        publicDocumentService.incrementDownloads(1L);

        // Then
        verify(publicDocumentMapper, times(1)).incrementDownloads(1L);
    }

    @Test
    void testListLatest() {
        // Given
        List<PublicDocument> documents = new ArrayList<>();
        documents.add(document);
        when(publicDocumentMapper.selectList(any())).thenReturn(documents);

        // When
        List<PublicDocumentVO> result = publicDocumentService.listLatest(10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("2025年招生简章", result.get(0).getTitle());
    }
}
