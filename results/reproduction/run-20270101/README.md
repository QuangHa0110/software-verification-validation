# Chạy lại thực nghiệm: run-20270101

Chạy lại thực nghiệm trên commit `ec9196a` và đối chiếu với số liệu đã chốt (tag `m5-data-frozen`). Số liệu gốc trong `results/comparison/` không bị sửa.

## Môi trường

Windows 11, i7-11850H (16 luồng), 32 GB RAM; Java 25.0.2 (`release=17`, bản gốc dùng JDK 17); Maven 3.9.12; Python 3.12.10; codex-cli 0.172.0 (bản gốc 0.171.0).

## Kết quả

| Hạng mục | Kết quả |
|---|---|
| `pytest tools/tests` | 147/147 đạt |
| Đo lại coverage và mutation | 101/101 lượt trùng số liệu đã chốt; 12 lượt chỉ khác chỉ số bytecode của PIT |
| Demo offline (`demo.py --offline --no-pause`) | đủ 10 bước, exit 0 |
| Sinh test mới bằng codex (P3 run-11) | 29/29 hợp lệ; coverage 100%; mutation 100% (120/121, 1 mutant tương đương) |
| Test tràn số (`test-suites/bo-sung`) | 6 test, 4 fail trên cả subject và reference (tái hiện lỗi có chủ đích), 2 test đối chứng đạt |

### Trung bình theo phương pháp (đo lại)

| Phương pháp | n | Branch coverage (%) | Mutation score (%) |
|---|---:|---:|---:|
| p1-manual | 1 | 100.00 | 99.17 |
| p2-random | 10 | 76.78 | 64.33 |
| p3-direct-llm | 10 | 100.00 | 100.00 |
| p4-coverage-guided | 10 | 100.00 | 100.00 |
| p4b-mutation-feedback | 10 | 100.00 | 100.00 |
| p3r-spec-only | 10 | 100.00 | 100.00 |
| p4r-coverage-guided | 10 | 100.00 | 100.00 |
| p4br-mutation-feedback | 10 | 100.00 | 100.00 |
| p3w-weak-llm | 10 | 99.66 | 95.00 |
| p4w-coverage-guided | 10 | 99.94 | 95.00 |
| p4bw-mutation-feedback | 10 | 99.94 | 98.50 |

## Khác biệt so với bản gốc

- **Thời gian (`execution_s`) không so được:** đo 3 lượt song song trên CPU bão hoà; trừ 3 lượt đầu, Maven chạy với `-XX:TieredStopAtLevel=1 -XX:+UseSerialGC` và ưu tiên thấp.
- **PIT:** biên dịch bằng JDK 25 làm chỉ số bytecode của một số mutant khác đi.
- **Khoá file trên Windows:** Defender hoặc Search Indexer giữ file vừa ghi, làm bước xuất kết quả của `measure.py` lỗi `[WinError 5]`. Đo qua `scripts/measure_retry.py` (thử lại khi gặp `PermissionError`), không sửa mã dự án.
- **`tool_events = 2` ở run-11:** là 2 cảnh báo cấu hình codex đã lỗi thời (`[features].multi_agent`), không phải mô hình dùng công cụ.
- Ngoài thời gian, `analysis/summary.md` chỉ khác bản gốc ở cột "Source" của bảng mutant tương đương.

## Chưa chạy

- Không sinh lại toàn bộ test bằng LLM (tốn quota và sẽ thay dữ liệu đã chốt); chỉ sinh thêm 1 lượt P3.
- Không chạy trực tiếp chuỗi LLM yếu vì máy không có `agy`; bộ test đã lưu vẫn được đo lại.

## Chạy lại

Nên chạy trong một worktree riêng vì đợt đo ghi đè `results/coverage` và `results/mutation`. `run_batch.py` bỏ qua các lượt đã có trong `raw/`.

```
python results/reproduction/run-20270101/scripts/run_batch.py --jobs 3
python results/reproduction/run-20270101/scripts/compare.py
```

Thư mục: `raw/` (số đo), `analysis/` (bảng tổng hợp, không kèm hình), `logs/`, `live-llm/`, `scripts/`, `batch-log.jsonl`.
