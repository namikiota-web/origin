import { createTodo, fetchTodos } from "./api/todoApi";

async function run(): Promise<void> {
  try {
    const created = await createTodo("TypeScript から API を呼ぶ");
    console.log("作成完了:", created);

    const todos = await fetchTodos();
    console.log("一覧取得:", todos);
  } catch (error: unknown) {
    if (error instanceof Error) {
      console.error("エラー:", error.message);
    } else {
      console.error("予期しないエラー:", error);
    }
  }
}

void run();