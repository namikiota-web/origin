import type { CreateTodoRequest, Todo } from "../types/todo";

const DEFAULT_BASE_URL = "http://localhost:8080/api/todos";

export async function fetchTodos(baseUrl: string = DEFAULT_BASE_URL): Promise<Todo[]> {
  const response = await fetch(baseUrl, {
    method: "GET",
    headers: {
      Accept: "application/json",
    },
  });

  if (!response.ok) {
    throw new Error(`TODO一覧の取得に失敗しました: status=${response.status}`);
  }

  const data: Todo[] = await response.json();
  return data;
}

export async function createTodo(
  title: string,
  baseUrl: string = DEFAULT_BASE_URL,
): Promise<Todo> {
  const trimmedTitle = title.trim();
  if (trimmedTitle.length === 0) {
    throw new Error("title は空文字にできません。");
  }

  const payload: CreateTodoRequest = { title: trimmedTitle };

  const response = await fetch(baseUrl, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Accept: "application/json",
    },
    body: JSON.stringify(payload),
  });

  if (!response.ok) {
    throw new Error(`TODOの作成に失敗しました: status=${response.status}`);
  }

  const created: Todo = await response.json();
  return created;
}