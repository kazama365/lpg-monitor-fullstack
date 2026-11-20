namespace LpgMonitor.Client.Models;

public sealed class DashboardSnapshot
{
    public bool DemoData { get; set; } = true;
    public int AlertThresholdPpm { get; set; } = 1000;
    public int CurrentReadingPpm { get; set; } = 128;
    public string SensorPodStatus { get; set; } = "Demo online";
    public string DisplayHubStatus { get; set; } = "Demo online";
    public DateTimeOffset? LastUpdatedUtc { get; set; }
    public double? TemperatureC { get; set; }
    public double? HumidityPct { get; set; }
    public DateTimeOffset? EnvironmentSampledAtUtc { get; set; }
    public List<ReadingSample> History { get; set; } = [];

    public static DashboardSnapshot CreateDemo()
    {
        int[] values = [116, 122, 118, 132, 126, 138, 131, 124, 142, 135, 129, 151,
            146, 139, 158, 149, 144, 162, 154, 147, 169, 153, 142, 128];
        var now = DateTimeOffset.UtcNow;
        return new DashboardSnapshot
        {
            DemoData = true,
            AlertThresholdPpm = 1000,
            CurrentReadingPpm = values[^1],
            SensorPodStatus = "Demo online",
            DisplayHubStatus = "Demo online",
            LastUpdatedUtc = now,
            History = values.Select((ppm, index) => new ReadingSample
            {
                GasPpm = ppm,
                RecordedAtUtc = now.AddHours(index - values.Length + 1)
            }).ToList()
        };
    }
}

public sealed class ReadingSample
{
    public int GasPpm { get; set; }
    public DateTimeOffset RecordedAtUtc { get; set; }
}
