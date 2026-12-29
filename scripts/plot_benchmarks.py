import sys
from pathlib import Path
import pandas as pd
import matplotlib.pyplot as plt

STYLES = {
    "Bubble Sort": {
        "color": "#1f77b4",
        "linestyle": "-",
        "marker": "o",
        "linewidth": 3.0,
        "markersize": 7,
        "zorder": 2,
    },
    "Selection Sort": {
        "color": "#ff7f0e",
        "linestyle": "--",
        "marker": "s",
        "linewidth": 2.2,
        "markersize": 6,
        "zorder": 3,
    },
    "Interpolation Search": {
        "color": "#ff7f0e",
        "linestyle": "-",
        "marker": "o",
        "linewidth": 2.2,
        "markersize": 6,
        "zorder": 3,
    },
    "Fibonacci Search": {
        "color": "#1f77b4",
        "linestyle": "-",
        "marker": "s",
        "linewidth": 2.2,
        "markersize": 6,
        "zorder": 2,
    },
}


def plot_metric(df, x_col, y_col, group_col, title, y_label, output_path):
    plt.figure(figsize=(8, 5))
    for label, group in df.groupby(group_col):
        group_sorted = group.sort_values(x_col)
        style = STYLES.get(label, {"marker": "o", "linewidth": 2.0})
        plt.plot(
            group_sorted[x_col],
            group_sorted[y_col],
            label=label,
            **style,
        )

    plt.title(title, fontsize=12, fontweight="bold")
    plt.xlabel("Ukuran Data (n)")
    plt.ylabel(y_label)
    plt.xticks(sorted(df[x_col].unique()))
    plt.grid(True, linestyle="--", alpha=0.6)
    plt.legend()
    plt.tight_layout()
    plt.savefig(output_path, dpi=200)
    plt.close()
    print(f"Tersimpan: {output_path}")


def main():
    csv_path = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("out/benchmark_patient_queue.csv")
    if not csv_path.exists():
        print(f"File tidak ditemukan: {csv_path}")
        sys.exit(1)

    out_dir = Path("out/charts")
    out_dir.mkdir(parents=True, exist_ok=True)

    df = pd.read_csv(csv_path)

    sort_condition = "Random"
    search_pos = "Tengah"

    sort_df = df[(df["category"] == "sort") & (df["condition_or_pos"] == sort_condition)]
    search_df = df[(df["category"] == "search") & (df["condition_or_pos"] == search_pos)]

    case_name = (
        df["case_study"].iloc[0]
        if "case_study" in df.columns and not df.empty
        else "Benchmark"
    )

    # 1. Sorting: Waktu Eksekusi
    plot_metric(
        sort_df,
        x_col="size",
        y_col="avg_time_ns",
        group_col="algorithm",
        title=f"Waktu Eksekusi Sorting ({case_name} - {sort_condition})",
        y_label="Rata-rata Waktu (ns)",
        output_path=out_dir / "01_sort_time_random.png",
    )

    # 2. Sorting: Jumlah Perbandingan
    plot_metric(
        sort_df,
        x_col="size",
        y_col="avg_comparisons",
        group_col="algorithm",
        title=f"Jumlah Perbandingan Sorting ({case_name} - {sort_condition})",
        y_label="Rata-rata Perbandingan",
        output_path=out_dir / "02_sort_comparisons_random.png",
    )

    # 3. Searching: Waktu Eksekusi
    plot_metric(
        search_df,
        x_col="size",
        y_col="avg_time_ns",
        group_col="algorithm",
        title=f"Waktu Eksekusi Searching ({case_name} - Target {search_pos})",
        y_label="Rata-rata Waktu (ns)",
        output_path=out_dir / "03_search_time_tengah.png",
    )

    # 4. Searching: Jumlah Perbandingan
    plot_metric(
        search_df,
        x_col="size",
        y_col="avg_comparisons",
        group_col="algorithm",
        title=f"Jumlah Perbandingan Searching ({case_name} - Target {search_pos})",
        y_label="Rata-rata Perbandingan",
        output_path=out_dir / "04_search_comparisons_tengah.png",
    )

    sort_pivot = sort_df.pivot(
        index="size",
        columns="algorithm",
        values=["avg_time_ns", "avg_comparisons", "avg_swaps"],
    )
    print("\n=== Sorting (Random) ===")
    print(sort_pivot.to_string())

    search_pivot = search_df.pivot(
        index="size",
        columns="algorithm",
        values=["avg_time_ns", "avg_comparisons"],
    )
    print("\n=== Searching (Target Tengah) ===")
    print(search_pivot.to_string())

if __name__ == "__main__":
    main()