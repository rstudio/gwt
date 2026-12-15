/*
 * Copyright 2011 Google Inc.
 * 
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 * 
 * http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */
package com.google.gwt.user.cellview.client;

import com.google.gwt.cell.client.AbstractCell;
import com.google.gwt.cell.client.TextCell;
import com.google.gwt.core.client.GWT;
import com.google.gwt.dom.builder.shared.TableRowBuilder;
import com.google.gwt.dom.client.Element;
import com.google.gwt.dom.client.NodeList;
import com.google.gwt.dom.client.TableCellElement;
import com.google.gwt.dom.client.TableElement;
import com.google.gwt.dom.client.TableRowElement;
import com.google.gwt.dom.client.TableSectionElement;
import com.google.gwt.safehtml.shared.SafeHtmlBuilder;
import com.google.gwt.user.cellview.client.DataGrid.Resources;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.Widget;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

/**
 * Tests for {@link DataGrid}.
 */
public class DataGridTest extends AbstractCellTableTestBase<DataGrid<String>> {
  
  /**
   * Test if the dataGridWidget style is applied.
   */
  public void testDataGridWidgetStyle() {
    Resources res = GWT.create(Resources.class); 
    DataGrid<String> dataGrid = new DataGrid<String>(20, res);
    
    String dataGridWidgetStyle = res.dataGridStyle().dataGridWidget();
    
    TableElement tableElem = dataGrid.getElement().cast();
    assertTrue(tableElem.getClassName().contains(dataGridWidgetStyle));
  }
  
  /**
   * Test that if a header builder does not add any rows, the header is hidden.
   */
  public void testHeaderBuilderEmpty() {
    DataGrid<String> table = createAbstractHasData();
    RootPanel.get().add(table);
    HeaderBuilder<String> emptyHeader = new AbstractHeaderOrFooterBuilder<String>(table, false) {
      @Override
      protected boolean buildHeaderOrFooterImpl() {
        return false;
      }
    };
    HeaderBuilder<String> notEmptyHeader = new AbstractHeaderOrFooterBuilder<String>(table, false) {
      @Override
      protected boolean buildHeaderOrFooterImpl() {
        return true;
      }
    };
    FooterBuilder<String> emptyFooter = new AbstractHeaderOrFooterBuilder<String>(table, true) {
      @Override
      protected boolean buildHeaderOrFooterImpl() {
        return false;
      }
    };
    FooterBuilder<String> notEmptyFooter = new AbstractHeaderOrFooterBuilder<String>(table, true) {
      @Override
      protected boolean buildHeaderOrFooterImpl() {
        return true;
      }
    };

    // Header is empty, footer is not.
    table.setHeaderBuilder(emptyHeader);
    table.setFooterBuilder(notEmptyFooter);
    table.getPresenter().flush();
    assertFalse(table.tableHeader.isAttached());
    assertTrue(table.tableFooter.isAttached());

    // Footer is empty, header is not.
    table.setHeaderBuilder(notEmptyHeader);
    table.setFooterBuilder(emptyFooter);
    table.getPresenter().flush();
    assertTrue(table.tableHeader.isAttached());
    assertFalse(table.tableFooter.isAttached());

    RootPanel.get().remove(table);
  }

  /**
   * Test that the header, body and footer tables read as one ARIA table.
   */
  public void testTableRoles() {
    DataGrid<String> table = createRoleTestGrid();

    assertEquals("table", table.getElement().getAttribute("role"));
    assertEquals("presentation", table.tableHeader.getElement().getAttribute("role"));
    assertEquals("presentation", table.tableData.getElement().getAttribute("role"));
    assertEquals("presentation", table.tableFooter.getElement().getAttribute("role"));
    assertEquals("rowgroup", table.getTableHeadElement().getAttribute("role"));
    assertEquals("rowgroup", table.getTableBodyElement().getAttribute("role"));
    assertEquals("rowgroup", table.getTableFootElement().getAttribute("role"));

    TableRowElement headerRow = table.getTableHeadElement().getRows().getItem(0);
    assertEquals("row", headerRow.getAttribute("role"));
    for (int c = 0; c < 3; c++) {
      assertEquals("columnheader", headerRow.getCells().getItem(c).getAttribute("role"));
    }
    for (int r = 0; r < 3; r++) {
      TableRowElement row = table.getRowElement(r);
      assertEquals("row", row.getAttribute("role"));
      for (int c = 0; c < 3; c++) {
        assertEquals("cell", row.getCells().getItem(c).getAttribute("role"));
      }
    }

    RootPanel.get().remove(table);
  }

  /**
   * Test that rows replaced by a partial redraw get roles too.
   */
  public void testTableRolesAfterPartialRedraw() {
    DataGrid<String> table = createRoleTestGrid();

    table.setRowData(1, Arrays.asList("B"));
    table.getPresenter().flush();
    TableRowElement row = table.getRowElement(1);
    assertEquals("B", row.getCells().getItem(0).getInnerText());
    assertEquals("row", row.getAttribute("role"));
    assertEquals("cell", row.getCells().getItem(1).getAttribute("role"));

    RootPanel.get().remove(table);
  }

  /**
   * Test that a partial redraw only stamps the rows it inserts, so updating
   * one row doesn't walk the whole body.
   */
  public void testPartialRedrawOnlyStampsNewRows() {
    DataGrid<String> table = createRoleTestGrid();

    table.getRowElement(0).removeAttribute("role");
    table.setRowData(1, Arrays.asList("B"));
    table.getPresenter().flush();
    assertFalse(table.getRowElement(0).hasAttribute("role"));
    assertEquals("row", table.getRowElement(1).getAttribute("role"));

    RootPanel.get().remove(table);
  }

  /**
   * Test that footer rows and their th cells get roles, like the header.
   */
  public void testTableRolesFooter() {
    DataGrid<String> table = createAbstractHasData();
    table.addColumn(new TextColumn<String>() {
      @Override
      public String getValue(String object) {
        return object;
      }
    }, new TextHeader("Name"), new TextHeader("Total"));
    RootPanel.get().add(table);
    table.setRowData(Arrays.asList("a"));
    table.getPresenter().flush();

    TableRowElement footerRow = table.getTableFootElement().getRows().getItem(0);
    assertEquals("row", footerRow.getAttribute("role"));
    TableCellElement footerCell = footerRow.getCells().getItem(0);
    assertEquals("Total", footerCell.getInnerText());
    assertEquals("columnheader", footerCell.getAttribute("role"));

    RootPanel.get().remove(table);
  }

  /**
   * Test that an empty role attribute counts as no role.
   */
  public void testTableRolesTreatEmptyRoleAsAbsent() {
    DataGrid<String> table = createRoleTestGrid();

    table.setTableBuilder(new DefaultCellTableBuilder<String>(table) {
      @Override
      public void buildRowImpl(String rowValue, int absRowIndex) {
        TableRowBuilder tr = startRow(rowValue);
        tr.attribute("role", "");
        tr.startTD().attribute("role", "").text(rowValue).endTD();
        tr.endTR();
      }
    });
    table.getPresenter().flush();
    TableRowElement row = table.getRowElement(0);
    assertEquals("row", row.getAttribute("role"));
    assertEquals("cell", row.getCells().getItem(0).getAttribute("role"));

    RootPanel.get().remove(table);
  }

  /**
   * Test that a row the builder marks presentational keeps that role and its
   * cells get none.
   */
  public void testTableRolesKeepExplicitRoles() {
    DataGrid<String> table = createRoleTestGrid();

    table.setTableBuilder(new DefaultCellTableBuilder<String>(table) {
      @Override
      public void buildRowImpl(String rowValue, int absRowIndex) {
        super.buildRowImpl(rowValue, absRowIndex);
        if (absRowIndex == 0) {
          TableRowBuilder tr = startRow(rowValue);
          tr.attribute("role", "presentation");
          tr.startTD().colSpan(3).endTD();
          tr.endTR();
        }
      }
    });
    table.getPresenter().flush();
    TableRowElement layoutRow = table.getTableBodyElement().getRows().getItem(1);
    assertEquals("presentation", layoutRow.getAttribute("role"));
    assertFalse(layoutRow.getCells().getItem(0).hasAttribute("role"));
    assertEquals("row", table.getTableBodyElement().getRows().getItem(2).getAttribute("role"));

    RootPanel.get().remove(table);
  }

  /**
   * Test that a sorted header carries both its role and aria-sort.
   */
  public void testTableRolesKeepAriaSort() {
    DataGrid<String> table = createRoleTestGrid();

    table.getColumnSortList().push(table.getColumn(2));
    table.redrawHeaders();
    TableCellElement th = table.getTableHeadElement().getRows().getItem(0).getCells().getItem(2);
    assertEquals("columnheader", th.getAttribute("role"));
    assertEquals("ascending", th.getAttribute("aria-sort"));

    RootPanel.get().remove(table);
  }

  /**
   * Test that a disabled (null) loading indicator leaves no blank row in the
   * grid while it loads.
   */
  public void testNullLoadingIndicatorAddsNoRow() {
    DataGrid<String> table = createAbstractHasData(new TextCell());
    table.setLoadingIndicator(new Label("Loading"));
    table.setLoadingIndicator(null);
    RootPanel.get().add(table);
    table.getPresenter().flush();

    // While loading, the only td in the grid is the indicator container's.
    NodeList<Element> tds = table.getElement().getElementsByTagName("td");
    assertEquals(1, tds.getLength());
    assertFalse(tds.getItem(0).hasAttribute("role"));
    assertFalse(tds.getItem(0).getParentElement().hasAttribute("role"));

    RootPanel.get().remove(table);
  }

  /**
   * Test that a th in the body is a row header.
   */
  public void testTableRolesBodyThIsRowHeader() {
    DataGrid<String> table = createRoleTestGrid();

    table.setTableBuilder(new DefaultCellTableBuilder<String>(table) {
      @Override
      public void buildRowImpl(String rowValue, int absRowIndex) {
        TableRowBuilder tr = startRow(rowValue);
        tr.startTH().text(rowValue).endTH();
        tr.startTD().text(rowValue).endTD();
        tr.endTR();
      }
    });
    table.getPresenter().flush();
    TableRowElement row = table.getRowElement(0);
    assertEquals("rowheader", row.getCells().getItem(0).getAttribute("role"));
    assertEquals("cell", row.getCells().getItem(1).getAttribute("role"));

    RootPanel.get().remove(table);
  }

  /**
   * Test that the loading and empty-table messages, which replace the body
   * table, read as a row of the grid rather than a table of their own.
   */
  public void testLoadingAndEmptyMessagesArePresentational() {
    DataGrid<String> table = createAbstractHasData(new TextCell());
    Label loading = new Label("Loading");
    Label empty = new Label("Empty");
    table.setLoadingIndicator(loading);
    table.setEmptyTableWidget(empty);

    // A grid with no data yet is loading.
    RootPanel.get().add(table);
    table.getPresenter().flush();
    assertTrue(loading.isAttached());
    assertMessageRoles(table, loading);

    table.setRowData(new ArrayList<String>());
    table.getPresenter().flush();
    assertTrue(empty.isAttached());
    assertMessageRoles(table, empty);

    RootPanel.get().remove(table);
  }

  /**
   * Test that a table can direct keyboard selection to an element its cell
   * rendered, in place of the div the default table builder wraps cells in.
   */
  public void testKeyboardSelectedElementOverride() {
    DataGrid<String> table = new DataGrid<String>() {
      @Override
      protected Element getKeyboardSelectedElement(TableCellElement td) {
        NodeList<Element> buttons = td.getElementsByTagName("button");
        return buttons.getLength() > 0 ? buttons.getItem(0) : super.getKeyboardSelectedElement(td);
      }
    };
    table.addColumn(new Column<String, String>(new AbstractCell<String>() {
      @Override
      public void render(Context context, String value, SafeHtmlBuilder sb) {
        sb.appendHtmlConstant("<button tabindex=\"-1\">").appendEscaped(value).appendHtmlConstant(
            "</button>");
      }
    }) {
      @Override
      public String getValue(String object) {
        return object;
      }
    });
    table.addColumn(new TextColumn<String>() {
      @Override
      public String getValue(String object) {
        return object;
      }
    });
    table.setRowData(Arrays.asList("a", "b", "c"));
    RootPanel.get().add(table);
    table.getPresenter().flush();

    // The first row is keyboard selected by default.
    TableCellElement first = table.getRowElement(0).getCells().getItem(0);
    Element firstButton = first.getElementsByTagName("button").getItem(0);
    assertEquals(0, firstButton.getTabIndex());
    assertFalse(first.getFirstChildElement().hasAttribute("tabindex"));
    assertSame(firstButton, table.getKeyboardSelectedElement());

    // Moving the selection moves the tab stop to the new row's button.
    table.setKeyboardSelectedRow(1, false);
    table.getPresenter().flush();
    TableCellElement second = table.getRowElement(1).getCells().getItem(0);
    Element secondButton = second.getElementsByTagName("button").getItem(0);
    assertEquals(0, secondButton.getTabIndex());
    assertFalse(second.getFirstChildElement().hasAttribute("tabindex"));
    assertSame(secondButton, table.getKeyboardSelectedElement());

    // The button left behind is not a tab stop again.
    assertEquals(-1, firstButton.getTabIndex());

    // A cell without a button keeps the default element.
    table.setKeyboardSelectedColumn(1, false);
    table.getPresenter().flush();
    TableCellElement text = table.getRowElement(1).getCells().getItem(1);
    assertSame(text.getFirstChildElement(), table.getKeyboardSelectedElement());
    assertEquals(0, text.getFirstChildElement().getTabIndex());
    assertEquals(-1, secondButton.getTabIndex());

    RootPanel.get().remove(table);
  }

  /**
   * Test that a cell still gets its resetFocus call, with its own parent
   * element, when keyboard selection is directed at an element inside it.
   */
  public void testKeyboardSelectedElementOverrideResetsFocusOnCell() {
    final Element[] resetParent = new Element[1];
    DataGrid<String> table = new DataGrid<String>() {
      @Override
      protected Element getKeyboardSelectedElement(TableCellElement td) {
        return td.getElementsByTagName("button").getItem(0);
      }
    };
    table.addColumn(new Column<String, String>(new AbstractCell<String>() {
      @Override
      public void render(Context context, String value, SafeHtmlBuilder sb) {
        sb.appendHtmlConstant("<button tabindex=\"-1\">").appendEscaped(value).appendHtmlConstant(
            "</button>");
      }

      @Override
      public boolean resetFocus(Context context, Element parent, String value) {
        resetParent[0] = parent;
        return false;
      }
    }) {
      @Override
      public String getValue(String object) {
        return object;
      }
    });
    table.setRowData(Arrays.asList("a", "b"));
    RootPanel.get().add(table);
    table.getPresenter().flush();

    table.resetFocusOnCell();
    TableCellElement td = table.getRowElement(0).getCells().getItem(0);
    assertSame(td.getFirstChildElement(), resetParent[0]);

    RootPanel.get().remove(table);
  }

  /**
   * Test that the override is not asked about a cell when there is none: an
   * empty table has no keyboard selected cell.
   */
  public void testKeyboardSelectedElementOverrideWithNoRows() {
    DataGrid<String> table = new DataGrid<String>() {
      @Override
      protected Element getKeyboardSelectedElement(TableCellElement td) {
        return td.getElementsByTagName("button").getItem(0);
      }
    };
    table.addColumn(new TextColumn<String>() {
      @Override
      public String getValue(String object) {
        return object;
      }
    });
    table.setRowData(new ArrayList<String>());
    RootPanel.get().add(table);
    table.getPresenter().flush();

    assertNull(table.getKeyboardSelectedElement());

    // Rows arriving, and going again, redraw the table without throwing.
    table.setRowData(Arrays.asList("a"));
    table.getPresenter().flush();
    table.setRowData(new ArrayList<String>());
    table.setRowCount(0);
    table.getPresenter().flush();
    assertNull(table.getKeyboardSelectedElement());

    RootPanel.get().remove(table);
  }

  /**
   * Test that the cell parent stops being a tab stop when a cell selected
   * while the override returned null later has an element for it to return.
   */
  public void testKeyboardSelectedElementOverrideClearsCellParent() {
    DataGrid<String> table = new DataGrid<String>() {
      @Override
      protected Element getKeyboardSelectedElement(TableCellElement td) {
        NodeList<Element> buttons = td.getElementsByTagName("button");
        return buttons.getLength() > 0 ? buttons.getItem(0) : null;
      }
    };
    table.addColumn(new TextColumn<String>() {
      @Override
      public String getValue(String object) {
        return object;
      }
    });
    table.setRowData(Arrays.asList("a", "b"));
    RootPanel.get().add(table);
    table.getPresenter().flush();

    // With no button yet, the cell parent is the tab stop.
    Element cellParent = table.getRowElement(0).getCells().getItem(0).getFirstChildElement();
    assertEquals(0, cellParent.getTabIndex());
    assertTrue(cellParent.hasAttribute("tabindex"));

    // The cell gains a button, then loses keyboard selection.
    cellParent.setInnerHTML("<button tabindex=\"-1\">a</button>");
    table.setKeyboardSelectedRow(1, false);
    table.getPresenter().flush();
    assertFalse(cellParent.hasAttribute("tabindex"));
    assertEquals(-1, cellParent.getFirstChildElement().getTabIndex());

    RootPanel.get().remove(table);
  }

  /**
   * Test that an override may return null for a cell with nothing to select,
   * and that selecting such a cell still leaves the table a tab stop.
   */
  public void testKeyboardSelectedElementOverrideReturnsNull() {
    DataGrid<String> table = new DataGrid<String>() {
      @Override
      protected Element getKeyboardSelectedElement(TableCellElement td) {
        return td != null && td.getCellIndex() == 0 ? super.getKeyboardSelectedElement(td) : null;
      }
    };
    for (int i = 0; i < 2; i++) {
      table.addColumn(new TextColumn<String>() {
        @Override
        public String getValue(String object) {
          return object;
        }
      });
    }
    table.setRowData(Arrays.asList("a", "b"));
    RootPanel.get().add(table);
    table.getPresenter().flush();

    table.setKeyboardSelectedRow(1, false);
    table.getPresenter().flush();
    TableCellElement td = table.getRowElement(1).getCells().getItem(0);
    assertEquals(0, td.getFirstChildElement().getTabIndex());
    Element other = table.getRowElement(1).getCells().getItem(1).getFirstChildElement();
    assertFalse(other.hasAttribute("tabindex"));

    table.setKeyboardSelectedColumn(1, false);
    table.getPresenter().flush();
    assertEquals(0, other.getTabIndex());
    assertSame(other, table.getKeyboardSelectedElement());
    assertFalse(td.getFirstChildElement().hasAttribute("tabindex"));

    RootPanel.get().remove(table);
  }

  @Override
  protected DataGrid<String> createAbstractHasData() {
    return new DataGrid<String>();
  }

  @Override
  protected String getHeaderCellRole() {
    return "columnheader";
  }

  /**
   * Assert that a message widget shown in the grid sits in a cell of a row of
   * a presentational table inside the grid.
   */
  private static void assertMessageRoles(DataGrid<String> table, Widget message) {
    Element td = message.getElement().getParentElement();
    Element tr = td.getParentElement();
    Element tbody = tr.getParentElement();
    Element tableElem = tbody.getParentElement();
    assertEquals("td", td.getTagName().toLowerCase(Locale.ROOT));
    assertTrue(table.getElement().isOrHasChild(tableElem));
    assertEquals("cell", td.getAttribute("role"));
    assertEquals("row", tr.getAttribute("role"));
    assertEquals("rowgroup", tbody.getAttribute("role"));
    assertEquals("presentation", tableElem.getAttribute("role"));
  }

  /**
   * Create an attached grid with three columns, the last one sortable, and
   * three rows.
   */
  private DataGrid<String> createRoleTestGrid() {
    DataGrid<String> table = createAbstractHasData(new TextCell());
    TextColumn<String> column = new TextColumn<String>() {
      @Override
      public String getValue(String object) {
        return object;
      }
    };
    column.setSortable(true);
    table.addColumn(column, new TextHeader("Name"));
    RootPanel.get().add(table);
    table.setRowData(Arrays.asList("a", "b", "c"));
    table.getPresenter().flush();
    return table;
  }

  @Override
  protected TableCellElement getBodyElement(DataGrid<String> table, int row, int column) {
    TableElement tableElem = table.tableData.getElement().cast();
    TableSectionElement tbody = tableElem.getTBodies().getItem(0);
    TableRowElement tr = tbody.getRows().getItem(row);
    return tr.getCells().getItem(column);
  }

  @Override
  protected int getHeaderCount(DataGrid<String> table) {
    TableElement tableElem = table.tableHeader.getElement().cast();
    TableSectionElement thead = tableElem.getTHead();
    if (thead.getRows().getLength() == 0) {
      return 0;
    }
    TableRowElement tr = thead.getRows().getItem(0);
    return tr.getCells().getLength();
  }

  @Override
  protected TableCellElement getHeaderElement(DataGrid<String> table, int column) {
    TableElement tableElem = table.tableHeader.getElement().cast();
    TableSectionElement thead = tableElem.getTHead();
    TableRowElement tr = thead.getRows().getItem(0);
    return tr.getCells().getItem(column);
  }
}
