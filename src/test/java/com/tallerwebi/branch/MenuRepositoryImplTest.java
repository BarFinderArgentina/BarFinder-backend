package com.tallerwebi.branch;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MenuRepositoryImplTest {

    @Mock
    private EntityManager entityManagerMock;

    @Mock
    private TypedQuery<Menu> menuQueryMock;

    @Mock
    private TypedQuery<MenuSection> sectionQueryMock;

    @Mock
    private TypedQuery<MenuItem> itemQueryMock;

    @InjectMocks
    private MenuRepositoryImpl menuRepository;

    private Menu menu;
    private MenuSection section;
    private UUID menuId;
    private UUID sectionId;
    private UUID branchId;

    @BeforeEach
    public void setUp() {
        menuId = UUID.randomUUID();
        sectionId = UUID.randomUUID();
        branchId = UUID.randomUUID();

        menu = Menu.builder()
                .id(menuId)
                .name("Carta Principal")
                .isActive(true)
                .build();

        section = MenuSection.builder()
                .id(sectionId)
                .name("Entradas")
                .orderIndex(1)
                .menu(menu)
                .build();
    }

    @Test
    @DisplayName("save con id null invoca persist")
    public void testSaveNewMenu() {
        Menu newMenu = Menu.builder().name("Nuevo Menú").build();

        Menu saved = menuRepository.save(newMenu);

        verify(entityManagerMock).persist(newMenu);
        assertSame(newMenu, saved);
    }

    @Test
    @DisplayName("save con id existente invoca merge")
    public void testSaveExistingMenu() {
        when(entityManagerMock.merge(menu)).thenReturn(menu);

        Menu merged = menuRepository.save(menu);

        verify(entityManagerMock).merge(menu);
        assertEquals(menu, merged);
    }

    @Test
    @DisplayName("update invoca merge")
    public void testUpdateMenu() {
        when(entityManagerMock.merge(menu)).thenReturn(menu);

        Menu updated = menuRepository.update(menu);

        verify(entityManagerMock).merge(menu);
        assertEquals(menu, updated);
    }

    @Test
    @DisplayName("findById retorna Optional con valor si existe")
    public void testFindByIdFound() {
        when(entityManagerMock.find(Menu.class, menuId)).thenReturn(menu);

        Optional<Menu> opt = menuRepository.findById(menuId);

        assertTrue(opt.isPresent());
        assertEquals("Carta Principal", opt.get().getName());
    }

    @Test
    @DisplayName("findById retorna Optional vacío si no existe")
    public void testFindByIdNotFound() {
        when(entityManagerMock.find(Menu.class, menuId)).thenReturn(null);

        Optional<Menu> opt = menuRepository.findById(menuId);

        assertTrue(opt.isEmpty());
    }

    @Test
    @DisplayName("findById retorna Optional vacío si el menú tiene deleted = true")
    public void testFindByIdDeleted() {
        Menu deletedMenu = Menu.builder().id(menuId).deleted(true).build();
        when(entityManagerMock.find(Menu.class, menuId)).thenReturn(deletedMenu);

        Optional<Menu> opt = menuRepository.findById(menuId);

        assertTrue(opt.isEmpty());
    }

    @Test
    @DisplayName("findByBranchId ejecuta consulta y retorna lista de menús")
    public void testFindByBranchId() {
        when(entityManagerMock.createQuery(anyString(), eq(Menu.class))).thenReturn(menuQueryMock);
        when(menuQueryMock.setParameter("branchId", branchId)).thenReturn(menuQueryMock);
        when(menuQueryMock.getResultList()).thenReturn(List.of(menu));

        List<Menu> menus = menuRepository.findByBranchId(branchId);

        assertNotNull(menus);
        assertEquals(1, menus.size());
        assertEquals("Carta Principal", menus.get(0).getName());
    }

    @Test
    @DisplayName("findActiveByBranchId ejecuta consulta filtrando activos")
    public void testFindActiveByBranchId() {
        when(entityManagerMock.createQuery(anyString(), eq(Menu.class))).thenReturn(menuQueryMock);
        when(menuQueryMock.setParameter("branchId", branchId)).thenReturn(menuQueryMock);
        when(menuQueryMock.getResultList()).thenReturn(List.of(menu));

        List<Menu> menus = menuRepository.findActiveByBranchId(branchId);

        assertNotNull(menus);
        assertEquals(1, menus.size());
    }

    @Test
    @DisplayName("deleteById con menú existente invoca remove")
    public void testDeleteByIdFound() {
        when(entityManagerMock.find(Menu.class, menuId)).thenReturn(menu);

        menuRepository.deleteById(menuId);

        verify(entityManagerMock).remove(menu);
    }

    @Test
    @DisplayName("deleteById con menú inexistente no invoca remove")
    public void testDeleteByIdNotFound() {
        when(entityManagerMock.find(Menu.class, menuId)).thenReturn(null);

        menuRepository.deleteById(menuId);

        verify(entityManagerMock, never()).remove(any());
    }

    @Test
    @DisplayName("saveSection con id null invoca persist")
    public void testSaveNewSection() {
        MenuSection newSection = MenuSection.builder().name("Postres").build();

        MenuSection saved = menuRepository.saveSection(newSection);

        verify(entityManagerMock).persist(newSection);
        assertSame(newSection, saved);
    }

    @Test
    @DisplayName("saveSection con id existente invoca merge")
    public void testSaveExistingSection() {
        when(entityManagerMock.merge(section)).thenReturn(section);

        MenuSection merged = menuRepository.saveSection(section);

        verify(entityManagerMock).merge(section);
        assertEquals(section, merged);
    }

    @Test
    @DisplayName("updateSection invoca merge")
    public void testUpdateSection() {
        when(entityManagerMock.merge(section)).thenReturn(section);

        MenuSection updated = menuRepository.updateSection(section);

        verify(entityManagerMock).merge(section);
        assertEquals(section, updated);
    }

    @Test
    @DisplayName("findSectionById retorna Optional con sección si existe")
    public void testFindSectionByIdFound() {
        when(entityManagerMock.find(MenuSection.class, sectionId)).thenReturn(section);

        Optional<MenuSection> opt = menuRepository.findSectionById(sectionId);

        assertTrue(opt.isPresent());
        assertEquals("Entradas", opt.get().getName());
    }

    @Test
    @DisplayName("findSectionById retorna Optional vacío si no existe")
    public void testFindSectionByIdNotFound() {
        when(entityManagerMock.find(MenuSection.class, sectionId)).thenReturn(null);

        Optional<MenuSection> opt = menuRepository.findSectionById(sectionId);

        assertTrue(opt.isEmpty());
    }

    @Test
    @DisplayName("findSectionsByMenuId ejecuta consulta y retorna secciones ordenadas")
    public void testFindSectionsByMenuId() {
        when(entityManagerMock.createQuery(anyString(), eq(MenuSection.class))).thenReturn(sectionQueryMock);
        when(sectionQueryMock.setParameter("menuId", menuId)).thenReturn(sectionQueryMock);
        when(sectionQueryMock.getResultList()).thenReturn(List.of(section));

        List<MenuSection> sections = menuRepository.findSectionsByMenuId(menuId);

        assertNotNull(sections);
        assertEquals(1, sections.size());
        assertEquals("Entradas", sections.get(0).getName());
    }

    @Test
    @DisplayName("deleteSection cuando la entidad está gestionada la remueve directamente")
    public void testDeleteSectionManaged() {
        when(entityManagerMock.contains(section)).thenReturn(true);

        menuRepository.deleteSection(section);

        verify(entityManagerMock).remove(section);
    }

    @Test
    @DisplayName("deleteSection cuando no está gestionada hace merge y remueve")
    public void testDeleteSectionUnmanaged() {
        when(entityManagerMock.contains(section)).thenReturn(false);
        when(entityManagerMock.merge(section)).thenReturn(section);

        menuRepository.deleteSection(section);

        verify(entityManagerMock).merge(section);
        verify(entityManagerMock).remove(section);
    }

    @Test
    @DisplayName("saveItem con id null persiste el ítem")
    public void testSaveNewItem() {
        MenuItem newItem = MenuItem.builder().price(100.0).build();

        MenuItem saved = menuRepository.saveItem(newItem);

        verify(entityManagerMock).persist(newItem);
        assertSame(newItem, saved);
    }

    @Test
    @DisplayName("saveItem con id no nulo hace merge")
    public void testSaveExistingItem() {
        UUID itemId = UUID.randomUUID();
        MenuItem existing = MenuItem.builder().id(itemId).price(100.0).build();
        when(entityManagerMock.merge(existing)).thenReturn(existing);

        MenuItem saved = menuRepository.saveItem(existing);

        verify(entityManagerMock).merge(existing);
        assertEquals(existing, saved);
    }

    @Test
    @DisplayName("updateItem invoca merge")
    public void testUpdateItem() {
        UUID itemId = UUID.randomUUID();
        MenuItem existing = MenuItem.builder().id(itemId).price(100.0).build();
        when(entityManagerMock.merge(existing)).thenReturn(existing);

        MenuItem updated = menuRepository.updateItem(existing);

        verify(entityManagerMock).merge(existing);
        assertEquals(existing, updated);
    }

    @Test
    @DisplayName("findItemById retorna Optional con ítem si existe")
    public void testFindItemByIdFound() {
        UUID itemId = UUID.randomUUID();
        MenuItem existing = MenuItem.builder().id(itemId).price(100.0).build();
        when(entityManagerMock.find(MenuItem.class, itemId)).thenReturn(existing);

        Optional<MenuItem> opt = menuRepository.findItemById(itemId);

        assertTrue(opt.isPresent());
        assertEquals(existing, opt.get());
    }

    @Test
    @DisplayName("findItemById retorna Optional vacío si no existe")
    public void testFindItemByIdNotFound() {
        UUID itemId = UUID.randomUUID();
        when(entityManagerMock.find(MenuItem.class, itemId)).thenReturn(null);

        Optional<MenuItem> opt = menuRepository.findItemById(itemId);

        assertTrue(opt.isEmpty());
    }

    @Test
    @DisplayName("findItemBySectionAndProduct retorna Optional con ítem si existe")
    public void testFindItemBySectionAndProductFound() {
        UUID prodId = UUID.randomUUID();
        MenuItem item = MenuItem.builder().id(UUID.randomUUID()).build();

        when(entityManagerMock.createQuery(anyString(), eq(MenuItem.class))).thenReturn(itemQueryMock);
        when(itemQueryMock.setParameter("sectionId", sectionId)).thenReturn(itemQueryMock);
        when(itemQueryMock.setParameter("productId", prodId)).thenReturn(itemQueryMock);
        when(itemQueryMock.getResultList()).thenReturn(List.of(item));

        Optional<MenuItem> opt = menuRepository.findItemBySectionAndProduct(sectionId, prodId);

        assertTrue(opt.isPresent());
        assertEquals(item, opt.get());
    }

    @Test
    @DisplayName("findItemBySectionAndProduct retorna Optional vacío si no existe")
    public void testFindItemBySectionAndProductNotFound() {
        UUID prodId = UUID.randomUUID();

        when(entityManagerMock.createQuery(anyString(), eq(MenuItem.class))).thenReturn(itemQueryMock);
        when(itemQueryMock.setParameter("sectionId", sectionId)).thenReturn(itemQueryMock);
        when(itemQueryMock.setParameter("productId", prodId)).thenReturn(itemQueryMock);
        when(itemQueryMock.getResultList()).thenReturn(List.of());

        Optional<MenuItem> opt = menuRepository.findItemBySectionAndProduct(sectionId, prodId);

        assertTrue(opt.isEmpty());
    }
}
