# HISTORY.md (springlearn2)

学習の履歴ログ。演習アプリの進捗、つまずいたポイント・Q&A、次にやりたいことを都度追記していく。
方針は`CLAUDE.md`を参照。

## 版の一覧(ソースノートで切り替える版。正本は git のタグ)

| 版 | 日付 | フォルダ | 変更メモ |
|---|---|---|---|
| v0 | 2026-11-16 | `todolist7x/` | 参考書7章のサンプル(元)。一覧・登録・更新・削除・検索・ページング |
| v1 | 2026-11-24 | `todolist8b/` | 多言語対応(i18n)。画面の文言とエラーメッセージを言語別ファイルに外出し |
| v2 | 2026-11-25 | `todolist9/` | 操作メッセージ(完了・警告・エラー)を画面上部に表示。表示部分はフラグメントで共通化 |
| v3 | 2026-12-13 | `todolist10/` | Todo と Task の1対多リレーション(@OneToMany / @ManyToOne)。一覧にタスク数、編集画面にタスク一覧を表示 |
| v4 | 2026-12-14 | `todolist10a/` | 編集画面でタスクも更新できるように(TaskData を追加し、TodoData に taskList)。更新後は編集画面に戻る |
| v5 | 2026-12-20 | `todolist10b/` | 編集画面でタスクを1件ずつ削除できるように([削除]リンク → /task/delete。TaskRepository を追加)。削除後は編集画面に戻り完了メッセージ |

## 演習アプリ別ログ

### todolist7x(ToDoアプリ、参考書のサンプル)

- 2026-11-16: 参考書のサンプル(`sampleSource/`)を`todolist7x/`にコピーしてプロジェクト作成。ビルド・起動(`GET /todo`)・DB接続(`tododb`)を確認済み
- 構成: `controller/TodoListController` → `service/TodoService` → `repository/TodoRepository`(JpaRepository) / `dao/TodoDaoImpl`(EntityManager で条件検索+ページング)。`form/TodoData`(入力フォーム)、`form/TodoQuery`(検索条件)、`entity/Todo`、`common/Utils`
- 前シーズンの todolist_ver1 との違い(ざっと見た範囲): Spring Boot 4.0.1 / Java 21、`@RequiredArgsConstructor`でのコンストラクタインジェクション、`hibernate-processor`(JPAメタモデル生成)の追加
- 2026-11-24: 参考書の7章版として `参考ソース/back/todolist7x/` に移動(読み取り専用。ソースノートの「元」)

### todolist8b(参考書8章のサンプル。テーマ: 多言語対応 i18n)

- 2026-11-24: 参考書の8章サンプル(`参考ソース/Todolist8b/`、Eclipse形式)から src・sql・Gradle設定を `todolist8b/` にコピーして、VSCodeで動く形にした。`gradlew build`(テスト含む)と起動を確認済み。ブラウザの言語が日本語なら日本語、英語なら英語で画面が出ることも確認した
- ソースノートに反映(元 = todolist7x / 改修後 = todolist8b を切り替えて表示、差分に色付け)

#### 7章 → 8章の変更ファイル(2026-11-24反映。空白・インデントだけの違いは除く)

| ファイル | 区分 | 変更の狙い(コードから読み取れる範囲) |
|---|---|---|
| `application.properties(.example)` | 変更 | `spring.messages.basename` でメッセージファイル(`i18n/FixedDisplayStrings`、`i18n/ValidationMessages`)を読み込む。`fallback-to-system-locale=false` で、該当言語が無いときはOSの言語ではなく既定ファイルを使う |
| `i18n/FixedDisplayStrings(_en/_ja).properties` | 追加 | 画面の固定文言(見出し・ボタン・選択肢・ページ送り)を言語別のファイルに外出し。`_ja` は `件名` のようなUnicodeエスケープで書かれている。既定ファイルは `Title(default)` となっていて、どのファイルが使われたか見分けられる |
| `i18n/ValidationMessages(_en/_ja).properties` | 追加 | 入力チェックのエラーメッセージを言語別に。キーは `NotBlank.todoData.title`(アノテーション名.オブジェクト名.フィールド名)形式と、独自チェック用(`DoubleSpace...`、`InvalidFormat...`、`Past...`) |
| `form/TodoData.java` | 変更 | `@NotBlank(message = "…")` などから `message` を削除。メッセージはファイルから自動で引かれる |
| `service/TodoService.java` | 変更 | `MessageSource` を注入し、独自チェックのエラー文を `messageSource.getMessage(キー, null, locale)` で取得。2つの `isValid` に `Locale` 引数を追加 |
| `controller/TodoListController.java` | 変更 | 検索・登録・更新の各メソッドに引数 `Locale locale` を追加して `isValid` に渡す。(インデントがスペース→タブに変わっているが、差分からは除外) |
| `templates/todoForm.html` | 変更 | 固定文言を `th:text="#{label.title}"` などに置き換え。各項目にHTMLコメントを追加 |
| `templates/todoList.html` | 変更 | 固定文言を `#{…}` に置き換え。ページ表示は `#{text.paging(現在, 全体)}` で引数つき。完了表示は `'__#{text.done}__'`(先行評価)。HTMLコメントを追加 |
| `settings.gradle` / `Todolist8bApplication.java` / テスト | 変更 | プロジェクト名・クラス名を 7x → 8b に変えただけ |

その他の小さな変更(2026-11-24 本人に確認済み):
- `todoList.html` 先頭の `${#locale.language}=<span th:text="${#locale.language}">` … 今の言語を画面に出す**動作確認用**
- `todoList.html` で `<hr>` が `</form>` の内側から外側に移動 … **特に狙いはない**(見た目もほぼ変わらない)

### todolist9(参考書9章のサンプル。テーマ: 操作メッセージの表示)= v2

- 2026-11-25: `参考ソース/Todolist9/` から src・sql・Gradle設定を `todolist9/` にコピー。`gradlew build`(テスト含む)成功。前回分の原本は `参考ソース/back/Todolist8b/` に移した
- ソースノートを版の切り替え式(v0〜v2、比較元を選べる)に作り替えた

#### 8章(v1) → 9章(v2)の変更ファイル(空白・インデントだけの違いは除く)

| ファイル | 区分 | 変更の狙い(コードから読み取れる範囲) |
|---|---|---|
| `common/OpMsg.java` | 追加 | 画面に出すメッセージの入れ物。`msgType`("I"=情報、"W"=警告、"E"=エラー)と `msgText` の2つ。Lombok の `@Data` `@AllArgsConstructor` |
| `i18n/OperationMessages(_en/_ja).properties` | 追加 | 操作メッセージの文言。キーは `msg.i.todo_created` のように「msg.種類.内容」。既定ファイル(言語なし)は無い |
| `application.properties(.example)` | 変更 | `spring.messages.basename` に `i18n/OperationMessages` を追加 |
| `controller/TodoListController.java` | 変更 | `MessageSource` を注入。検索で0件なら警告(W)、入力エラーならエラー(E)を `msg` として画面に渡す。登録・更新・削除の成功時は `RedirectAttributes.addFlashAttribute("msg", …)` で、リダイレクト先の一覧画面に情報(I)メッセージを渡す。コメントアウトされていた古い行を削除 |
| `templates/fragments.html` | 追加 | `th:fragment="msg_area"` で、`msg` の種類に応じてアイコンと色付きの枠でメッセージを出す部品 |
| `templates/todoList.html` / `todoForm.html` | 変更 | 先頭に `th:replace="~{fragments :: msg_area}"` で部品を差し込む。一覧の動作確認用の `${#locale.language}` 表示は削除 |
| `static/css/style.css` | 変更 | `.info_msg` `.warn_msg` `.err_msg`(青・黄・赤の枠)と、アイコンと文字の縦位置をそろえる `.va` を追加 |
| `static/icons/*.png` | 追加 | 情報・警告・エラーのアイコン画像3つ |
| `settings.gradle` / `Todolist9Application.java` / テスト | 変更 | プロジェクト名・クラス名を 8b → 9 に変えただけ |

### todolist10(参考書10章のサンプル。テーマ: Todo と Task の1対多リレーション)= v3

- 2026-12-13: `参考ソース/Todolist10/` から src・sql・Gradle設定を `todolist10/` にコピー。`gradlew build`(テスト含む)成功。前回分の原本は `参考ソース/back/Todolist9/` に移してある
- 画面の動作はまだ未確認(DB に `task` テーブルが必要。下の `create_todo_task.sql` 参照)。この SQL は `todo` のデータを消すので、本人の指示があるまで実行しない(2026-12-13)

#### 9章(v2) → 10章(v3)の変更ファイル(空白・インデントだけの違いは除く)

| ファイル | 区分 | 変更の狙い(コードから読み取れる範囲) |
|---|---|---|
| `entity/Task.java` | 追加 | `task` テーブルのエンティティ。`@ManyToOne` + `@JoinColumn(name = "todo_id")` で、どの Todo に属するかを `Todo todo` として持つ(多の側) |
| `entity/Todo.java` | 変更 | `@OneToMany(mappedBy = "todo", cascade = CascadeType.ALL)` で `List<Task> taskList` を追加(1の側)。`@ToString(exclude = "taskList")` は、Todo→Task→Todo… と toString が無限に呼び合うのを防ぐため |
| `sql/create_todo_task.sql` | 追加 | `todo` と `task` テーブルを作り直してサンプルデータを入れる(`DROP TABLE` するので、実行すると今の `todo` のデータは消える) |
| `controller/TodoListController.java` | 変更 | 一覧表示のあとに、全 Todo とその taskList をコンソールに出す処理を追加(`// 追加 ここから` の囲み)。リレーションで Task が取れているかの**動作確認用**と思われる |
| `templates/todoList.html` | 変更 | 一覧に「タスク」列を追加し、`${#lists.size(todo.taskList)}` でタスク数を表示 |
| `templates/todoForm.html` | 変更 | 編集画面の下に「■Task」としてタスク一覧の表を追加(`th:each="task:*{taskList}"`)。ただしフォームの `TodoData` には `taskList` が無いまま。参考書ではこのあと `TodoData` に追加する流れ(2026-12-13 本人に確認済み)。それまでは編集画面でエラーになる見込み |
| `i18n/FixedDisplayStrings_en/_ja.properties` | 変更 | 見出し用の `label.task`(Task / タスク)を追加 |
| `settings.gradle` / `Todolist10Application.java` / テスト | 変更 | プロジェクト名・クラス名を 9 → 10 に変えただけ |

### todolist10a(参考書10章の続き。テーマ: 編集画面でタスクを更新)= v4

- 2026-12-14: `参考ソース/Todolist10a/` から src・sql・Gradle設定を `todolist10a/` にコピー。`gradlew build`(テスト含む)成功。前回分の原本は `参考ソース/back/Todolist10/` に移してある。SQL は v3 と同じ(`create_todo_task.sql` はまだ実行しない)
- v3 で「フォームの `TodoData` に `taskList` が無い」とした点が、この版で埋まった

#### 10章(v3) → 10章の続き(v4)の変更ファイル(空白・インデントだけの違いは除く)

| ファイル | 区分 | 変更の狙い(コードから読み取れる範囲) |
|---|---|---|
| `form/TaskData.java` | 追加 | タスク1行分の入力フォーム(id・件名・期限・完了)。件名は `@NotBlank` |
| `form/TodoData.java` | 変更 | `@Valid List<TaskData> taskList` を追加。`@Valid` で、中の各 `TaskData` の入力チェックも行われる。`toEntity()` で各 `TaskData` を `Task` に変換し、`todo.addTask()` で Todo に足す(期限は `Utils.str2dateOrNull` で変換)。Javadoc を詳しく書き直し |
| `entity/Todo.java` | 変更 | `taskList` を `new ArrayList<>()` で初期化(null にしない)、`@OrderBy("id asc")` で id 順に並べる。`addTask(task)` で「Task 側に Todo をセット」と「リストに追加」を両方行う(双方向の参照をそろえる)。行末のコメント `// ①` を削除 |
| `entity/Task.java` | 変更 | `@AllArgsConstructor` `@NoArgsConstructor` を追加(`TodoData` で `new Task(id, null, 件名, 期限, 完了)` と書くため) |
| `service/TodoService.java` | 変更 | `isValid` にタスクの独自チェックを追加。件名が全角スペースだけ、期限が yyyy-mm-dd でない場合に、`taskList[n].title` のように何番目のタスクかを付けてエラーを登録(n が要るので拡張 for でなく普通の for) |
| `controller/TodoListController.java` | 変更 | 更新後のリダイレクト先を一覧(`/todo`)から編集画面(`/todo/{id}`)に変更 |
| `templates/todoForm.html` | 変更 | タスク一覧を表示だけから入力欄に。`th:each="task,stat:…"` の `stat.index` で `taskList[0].title` のような name を作る。id は hidden で送る。チェックボックスは未チェックでも `N` が送られるよう、`!` 付き name の hidden を併用。表示条件を `> 0` → `!= 0` に。見出し「■ToDo」を追加 |
| `i18n/FixedDisplayStrings_en/_ja.properties` | 変更 | `button.cancel` の文言を Cancel/キャンセル → Back/戻る に(更新後も編集画面に留まるため) |
| `i18n/ValidationMessages_en/_ja.properties` | 変更 | `NotBlank.taskList.title` を追加。`_ja` はファイル全体が日本語のまま → Unicodeエスケープ(`件名` など)に書き換わっているため、ノートでは全行が変更に見える(中身は1行追加だけ) |
| `settings.gradle` / `Todolist10aApplication.java` / テスト | 変更 | プロジェクト名・クラス名を 10 → 10a に変えただけ |

### todolist10b(参考書10章の続き。テーマ: 編集画面でタスクを削除)= v5

- 2026-12-20: `参考ソース/Todolist10b/` から src・sql・Gradle設定を `todolist10b/` にコピー。`gradlew build`(テスト含む)成功。前回分の原本は `参考ソース/back/Todolist10a/` に移してある。SQL は v4 と同じ
- ソースノートは v1〜v5 に(v0 は外れ、v0→v1 の差分だけを質問用に持つ)

#### 10章の続き(v4) → 10b(v5)の変更ファイル(空白・インデントだけの違いは除く)

| ファイル | 区分 | 変更の狙い(コードから読み取れる範囲) |
|---|---|---|
| `repository/TaskRepository.java` | 追加 | `Task` 用の `JpaRepository<Task, Integer>`。中身は空で、`deleteById` などは継承したものを使う |
| `controller/TodoListController.java` | 変更 | `TaskRepository` を注入。`GET /task/delete?task_id=…&todo_id=…` を受ける `deleteTask` を追加。`@RequestParam` で2つのidを受け取り、`taskRepository.deleteById(taskId)` で削除 → 完了メッセージ(I)を `addFlashAttribute` → 元の編集画面 `/todo/{todoId}` にリダイレクト |
| `templates/todoForm.html` | 変更 | タスク表に見出しなしの列を1つ足し、各行に `@{/task/delete(task_id=${task.id},todo_id=*{id})}` の削除リンクを置く(`@{…(名前=値,…)}` でクエリパラメータ付きURLになる) |
| `i18n/FixedDisplayStrings_en/_ja.properties` | 変更 | リンク文言 `link.delete`([Del] / [削除])を追加 |
| `i18n/OperationMessages_en/_ja.properties` | 変更 | `msg.i.task_deleted` を追加。`_ja` は日本語のまま → Unicodeエスケープに書き換わっているため、ノートでは全行が変更に見える(中身は1行追加だけ) |
| `settings.gradle` / `Todolist10bApplication.java` / テスト | 変更 | プロジェクト名・クラス名を 10a → 10b に変えただけ |

---

## つまずきポイント・Q&Aログ

(まだなし)

---

## 次にやりたいこと

1. ソースノートで 7章 → 8章(i18n)の差分を読む。特に `MessageSource` と `Locale` がどこから来るか、`#{…}` の仕組み
2. `todolist8b` を起動し、ブラウザの言語設定を英語にして表示とエラーメッセージが切り替わるのを確かめる
3. ソースノートで 8章 → 9章(v1 → v2)の差分を読む。特に `addFlashAttribute`(リダイレクトをまたいでメッセージを渡す仕組み)と、`th:fragment` / `th:replace`
4. `todolist9` を起動し、登録・更新・削除・0件検索・入力エラーでメッセージが出るのを確かめる
5. ソースノートで 9章 → 10章(v2 → v3)の差分を読む。特に `@OneToMany` / `@ManyToOne` と `mappedBy`(どちらがテーブルの外部キーを持つか)、`cascade`、`@ToString(exclude)` が要る理由
6. `create_todo_task.sql` で `task` テーブルを作り(`todo` も作り直しになる)、`todolist10` を起動して一覧のタスク数とコンソール出力を確かめる
7. ソースノートで v3 → v4 の差分を読む。特に `@Valid` でリストの中までチェックされる仕組み、`taskList[0].title` 形式の name でリストにバインドされる仕組み、`addTask()` で双方向の参照をそろえる理由、チェックボックスの `!` 付き hidden
8. `todolist10a` を起動し、編集画面でタスクの件名・期限・完了を更新できること、入力エラーが該当の行に出ることを確かめる
9. ソースノートで v4 → v5 の差分を読む。特に `@RequestParam` でクエリパラメータを受け取る仕組み、Thymeleaf の `@{/path(名前=値)}` によるURL組み立て、`TaskRepository` を別に作って Task だけを削除している点
10. `todolist10b` を起動し、編集画面の[削除]リンクでタスクが消え、編集画面に戻って完了メッセージが出ることを確かめる
11. 参考書の章に沿って、ソースを読み・写経する
