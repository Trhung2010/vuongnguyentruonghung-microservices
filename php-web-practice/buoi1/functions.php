<?php
declare(strict_types=1);

/** Escape dữ liệu trước khi đưa vào HTML. */
function e(mixed $value): string
{
    return htmlspecialchars((string)$value, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

/** Chuẩn hóa khoảng trắng và viết hoa chữ cái đầu mỗi từ, hỗ trợ Unicode. */
function normalString(string $name): string
{
    $name = trim(preg_replace('/\s+/u', ' ', $name) ?? $name);
    return mb_convert_case($name, MB_CASE_TITLE, 'UTF-8');
}

/** Chuyển tên tiếng Việt thành alias URL không dấu, phân cách bằng dấu gạch ngang. */
function createAlias(string $name): string
{
    $name = trim($name);
    $ascii = iconv('UTF-8', 'ASCII//TRANSLIT//IGNORE', $name);
    $ascii = $ascii === false ? $name : $ascii;
    $ascii = strtolower($ascii);
    $alias = preg_replace('/[^a-z0-9]+/', '-', $ascii) ?? '';
    return trim($alias, '-');
}
