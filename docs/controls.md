# Controls: one working example of every common web control

Added in December 2026. The project's own pages (the OrangeHRM login and dashboard, the Demo Web
Shop register form) show only text boxes, buttons, radio buttons and messages. A framework is
judged on the controls it can drive, so this set adds one page object and at least one test for
every common control and browser feature, in the framework's own pattern:

- page objects in `src/main/java/io/github/logeshlodi/hybrid/pages/controls/` (one per practice page),
- tests in `src/test/java/io/github/logeshlodi/hybrid/tests/controls/`, extending `TestBase`,
- Excel data in `src/test/resources/testdata/controls-data.xlsx` (sheets `WebForm`, `Autocomplete`,
  `SecureLogin`) through `ControlDataProviders`, checked offline by `ControlDataProvidersTest`,
- site addresses in `config.properties` (`live.theInternet.url` and so on) through `practice/ControlUrls`,
- browser features beyond WebDriver (permissions, location, download folder, local storage) in
  `utils/BrowserFeatures`.

The pages are public practice sites with no local copy, so every controls test is in TestNG groups
`live` and `controls`. Run them with:

| What | Command |
|---|---|
| Every live test, controls included | `./mvnw verify -Plive` |
| Only the controls | `./mvnw verify -Plive -Dgroups=controls` |
| The controls suite file | `./mvnw test-compile exec:exec -Dsuite=suites/controls.xml` |
| One class | `./mvnw verify -Plive -Dtest=TablesTest` |

CI's `live` job runs them on every pull request (and the suite file once more), and fails when a
test is skipped. The everyday `./mvnw verify` stays offline and does not run them.

## What is covered, and where

| Control | Test (class.method) | Page object | Site and page |
|---|---|---|---|
| Text box, password, text area, native dropdown, datalist, check box, radio, range slider, date field, submit (Excel-driven) | `FormControlsTest.fillsAndSubmitsTheFormFromExcel` | `WebFormPage` | selenium.dev `web-form.html` |
| Disabled and read-only fields | `FormControlsTest.disabledAndReadonlyFields` | `WebFormPage` | selenium.dev `web-form.html` |
| Check boxes and radio buttons | `FormControlsTest.checkboxesAndRadioButtons` | `WebFormPage` | selenium.dev `web-form.html` |
| Native dropdown by text, value, index | `FormControlsTest.nativeDropdownThreeWays` | `WebFormPage` | selenium.dev `web-form.html` |
| Keyboard shortcut (Ctrl+A, Delete) | `FormControlsTest.keyboardShortcutClearsTheText` | `WebFormPage` | selenium.dev `web-form.html` |
| Range slider with keys | `FormControlsTest.rangeSliderWithKeys` | `WebFormPage` | selenium.dev `web-form.html` |
| Multi-select | `DropdownsTest.multiSelect` | `MultiSelectPage` | selenium.dev `formPage.html` |
| Text area that holds text | `DropdownsTest.textareaWithText` | `MultiSelectPage` | selenium.dev `formPage.html` |
| Custom dropdown (spans and list items) | `DropdownsTest.customDropdown` | `SelectMenuPage` | jQuery UI `selectmenu/default.html` |
| Autocomplete (Excel-driven) | `DropdownsTest.autocomplete` | `AutocompletePage` | jQuery UI `autocomplete/default.html` |
| JavaScript alert, confirm, prompt | `AlertsFramesWindowsTest.alert`, `confirm`, `prompt` | `AlertsPage` | the-internet `/javascript_alerts` |
| Nested frames | `AlertsFramesWindowsTest.nestedFrames` | `FramesPage` | the-internet `/nested_frames` |
| A form inside an iframe | `AlertsFramesWindowsTest.formInsideAnIframe` | `IframeFormPage` | selenium.dev `iframes.html` |
| New window, new tab | `AlertsFramesWindowsTest.newWindow`, `newTab` | `WindowsPage` | the-internet `/windows` |
| Hover menu | `MouseAndKeyboardTest.hover` | `HoversPage` | the-internet `/hovers` |
| Right-click menu | `MouseAndKeyboardTest.rightClickMenu` | `ContextMenuPage` | the-internet `/context_menu` |
| Double-click, right-click, mouse over | `MouseAndKeyboardTest.doubleClickAndContextClick` | `MouseActionsPage` | Test Pages `/pages/interaction/javascript-events/` |
| Drag and drop | `MouseAndKeyboardTest.dragAndDrop` | `DragAndDropPage` | jQuery UI `droppable/default.html` |
| Slider by keys and by dragging | `MouseAndKeyboardTest.slider` | `SliderPage` | the-internet `/horizontal_slider` |
| Special keys (Tab, Escape) | `MouseAndKeyboardTest.keys` | `KeyPressesPage` | the-internet `/key_presses` |
| Scrolling, infinite scroll | `MouseAndKeyboardTest.infiniteScroll` | `InfiniteScrollPage` | the-internet `/infinite_scroll` |
| File upload | `FilesTest.upload` | `FileUploadPage` | the-internet `/upload` |
| File download, file checked | `FilesTest.download` | `FileDownloadPage` | selenium.dev `downloads/download.html` |
| Static table | `TablesTest.staticTable` | `TablesPage` | the-internet `/tables` |
| Sortable table | `TablesTest.sortableTable` | `TablesPage` | the-internet `/tables` |
| Paginated table (every page) | `TablesTest.paginatedTable` | `PaginatedTablePage` | LetCode `/advancedtable` |
| Table search, page size, sort | `TablesTest.searchPageSizeAndSort` | `PaginatedTablePage` | LetCode `/advancedtable` |
| Wait for a hidden element, an added element | `WaitsTest.hiddenElementShownAfterLoading`, `elementAddedAfterLoading` | `DynamicPage` | the-internet `/dynamic_loading/1`, `/2` |
| Wait for an element to disappear, a field to be enabled | `WaitsTest.disappearingElement`, `fieldEnabledLater` | `DynamicPage` | the-internet `/dynamic_controls` |
| Date picker (calendar) | `WidgetsTest.datePicker` | `DatePickerPage` | jQuery UI `datepicker/default.html` |
| Tooltip | `WidgetsTest.tooltip` | `TooltipPage` | jQuery UI `tooltip/default.html` |
| Modal dialog | `WidgetsTest.modalDialog` | `ModalDialogPage` | jQuery UI `dialog/modal-confirmation.html` |
| Pop-up modal after load | `WidgetsTest.entryAdModal` | `EntryAdPage` | the-internet `/entry_ad` |
| Shadow DOM | `WidgetsTest.shadowDom` | `ShadowDomPage` | the-internet `/shadowdom` |
| In-page notification with a changing text | `WidgetsTest.notificationMessage` | `NotificationMessagePage` | the-internet `/notification_message_rendered` |
| Login form (Excel-driven) | `BrowserFeaturesTest.loginForm` | `SecureAreaLoginPage` | the-internet `/login` (login printed on the page) |
| HTTP basic authentication | `BrowserFeaturesTest.basicAuth` | `SecureAreaLoginPage` | the-internet `/basic_auth` (admin / admin, printed on its home page) |
| Cookies | `BrowserFeaturesTest.cookies` | (driver.manage()) | the-internet home page |
| Local storage | `BrowserFeaturesTest.localStorage` | `BrowserFeatures` | the-internet home page |
| Screenshots of the page and of an element | `BrowserFeaturesTest.screenshots` | `TestUtils` | the-internet home page |
| Links and broken links (HTTP status) | `BrowserFeaturesTest.links` | `LinksAndImagesPage` | the-internet `/status_codes` |
| Broken images | `BrowserFeaturesTest.brokenImages` | `LinksAndImagesPage` | the-internet `/broken_images` |
| Geolocation (made-up position) | `BrowserFeaturesTest.geolocation` | `GeolocationPage`, `BrowserFeatures` | the-internet `/geolocation` |
| Browser notification permission | `BrowserFeaturesTest.notificationPermission` | `BrowserFeatures` | the-internet home page |

Geolocation, notifications and the download folder use the Chrome DevTools Protocol, so they run in
Chrome and Edge and are skipped, with that reason, in Firefox and Safari. CI's live job uses Chrome,
so nothing is skipped there.

Not covered on purpose: network stubbing (Selenium can do it through CDP or BiDi, but it is a
Playwright or Cypress lesson; see the learning repos for those tools).

## Why these sites

They are the best-known public practice sites, each has a page made for the control, and none shows
CI browsers a bot check (December 2026). Sites behind Cloudflare checks (the nopCommerce demo this
project started on, the LambdaTest playground) were avoided. Logins in the tests are only the
practice logins that the sites print themselves.
