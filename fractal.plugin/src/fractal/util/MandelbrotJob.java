/**
 * 
 */
package fractal.util;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.core.runtime.jobs.IJobChangeListener;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.widgets.Display;

/**
 * @author mark
 * 
 */
public class MandelbrotJob extends Job
{
	private final Point			m_Size;
	private final Point			m_HalfSize;
	private final Integer[][]	m_Iterations;
	private final Double		m_CenterX;
	private final Double		m_CenterY;
	private final Double		m_ZoomFactor;
	private final Double		m_DivergenceCheck;
	private final Integer		m_ConvergenceMax;
	private Integer				m_ConvergenceCheck;
	private final Integer[][]	m_OutBuffer;

	public static int			colormap[]	= { 0x000083, 0x000087, 0x00008b,
			0x00008f, 0x000093, 0x000097, 0x00009b, 0x00009f, 0x0000a3,
			0x0000a7, 0x0000ab, 0x0000af, 0x0000b3, 0x0000b7, 0x0000bb,
			0x0000bf, 0x0000c3, 0x0000c7, 0x0000cb, 0x0000cf, 0x0000d3,
			0x0000d7, 0x0000db, 0x0000df, 0x0000e3, 0x0000e7, 0x0000eb,
			0x0000ef, 0x0000f3, 0x0000f7, 0x0000fb, 0x0000ff, 0x0003ff,
			0x0007ff, 0x000bff, 0x000fff, 0x0013ff, 0x0017ff, 0x001bff,
			0x001fff, 0x0023ff, 0x0027ff, 0x002bff, 0x002fff, 0x0033ff,
			0x0037ff, 0x003bff, 0x003fff, 0x0043ff, 0x0047ff, 0x004bff,
			0x004fff, 0x0053ff, 0x0057ff, 0x005bff, 0x005fff, 0x0063ff,
			0x0067ff, 0x006bff, 0x006fff, 0x0073ff, 0x0077ff, 0x007bff,
			0x007fff, 0x0083ff, 0x0087ff, 0x008bff, 0x008fff, 0x0093ff,
			0x0097ff, 0x009bff, 0x009fff, 0x00a3ff, 0x00a7ff, 0x00abff,
			0x00afff, 0x00b3ff, 0x00b7ff, 0x00bbff, 0x00bfff, 0x00c3ff,
			0x00c7ff, 0x00cbff, 0x00cfff, 0x00d3ff, 0x00d7ff, 0x00dbff,
			0x00dfff, 0x00e3ff, 0x00e7ff, 0x00ebff, 0x00efff, 0x00f3ff,
			0x00f7ff, 0x00fbff, 0x00ffff, 0x03ffff, 0x07fffb, 0x0bfff7,
			0x0ffff3, 0x13ffef, 0x17ffeb, 0x1bffe7, 0x1fffe3, 0x23ffdf,
			0x27ffdb, 0x2bffd7, 0x2fffd3, 0x33ffcf, 0x37ffcb, 0x3bffc7,
			0x3fffc3, 0x43ffbf, 0x47ffbb, 0x4bffb7, 0x4fffb3, 0x53ffaf,
			0x57ffab, 0x5bffa7, 0x5fffa3, 0x63ff9f, 0x67ff9b, 0x6bff97,
			0x6fff93, 0x73ff8f, 0x77ff8b, 0x7bff87, 0x7fff83, 0x83ff7f,
			0x87ff7b, 0x8bff77, 0x8fff73, 0x93ff6f, 0x97ff6b, 0x9bff67,
			0x9fff63, 0xa3ff5f, 0xa7ff5b, 0xabff57, 0xafff53, 0xb3ff4f,
			0xb7ff4b, 0xbbff47, 0xbfff43, 0xc3ff3f, 0xc7ff3b, 0xcbff37,
			0xcfff33, 0xd3ff2f, 0xd7ff2b, 0xdbff27, 0xdfff23, 0xe3ff1f,
			0xe7ff1b, 0xebff17, 0xefff13, 0xf3ff0f, 0xf7ff0b, 0xfbff07,
			0xfeff03, 0xfeff00, 0xfffb00, 0xfff700, 0xfff300, 0xffef00,
			0xffeb00, 0xffe700, 0xffe300, 0xffdf00, 0xffdb00, 0xffd700,
			0xffd300, 0xffcf00, 0xffcb00, 0xffc700, 0xffc300, 0xffbf00,
			0xffbb00, 0xffb700, 0xffb300, 0xffaf00, 0xffab00, 0xffa700,
			0xffa300, 0xff9f00, 0xff9b00, 0xff9700, 0xff9300, 0xff8f00,
			0xff8b00, 0xff8700, 0xff8300, 0xff7f00, 0xff7b00, 0xff7700,
			0xff7300, 0xff6f00, 0xff6b00, 0xff6700, 0xff6300, 0xff5f00,
			0xff5b00, 0xff5700, 0xff5300, 0xff4f00, 0xff4b00, 0xff4700,
			0xff4300, 0xff3f00, 0xff3b00, 0xff3700, 0xff3300, 0xff2f00,
			0xff2b00, 0xff2700, 0xff2300, 0xff1f00, 0xff1b00, 0xff1700,
			0xff1300, 0xff0f00, 0xff0b00, 0xff0700, 0xff0300, 0xff0000,
			0xfb0000, 0xf70000, 0xf30000, 0xef0000, 0xeb0000, 0xe70000,
			0xe30000, 0xdf0000, 0xdb0000, 0xd70000, 0xd30000, 0xcf0000,
			0xcb0000, 0xc70000, 0xc30000, 0xbf0000, 0xbb0000, 0xb70000,
			0xb30000, 0xaf0000, 0xab0000, 0xa70000, 0xa30000, 0x9f0000,
			0x9b0000, 0x970000, 0x930000, 0x8f0000, 0x8b0000, 0x870000,
			0x830000						};

	public MandelbrotJob(final String p_Name, final Integer[][] p_OutBuffer,
			final Point p_Size, final Double p_CenterX, final Double p_CenterY,
			final Double p_ZoomFactor, IJobChangeListener p_JobListener)
	{
		super(p_Name);
		m_OutBuffer = p_OutBuffer;
		m_Size = p_Size;
		m_HalfSize = new Point(m_Size.x / 2, m_Size.y / 2);
		m_Iterations = new Integer[m_Size.x][m_Size.y];
		m_CenterX = p_CenterX;
		m_CenterY = p_CenterY;
		m_ZoomFactor = p_ZoomFactor;
		m_ConvergenceMax = 255;
		m_DivergenceCheck = 4.0;

		addJobChangeListener(p_JobListener);
		setUser(true);
		setPriority(Job.LONG);
	}

	public Integer[][] getIterations()
	{
		return m_Iterations;
	}

	@Override
	public IStatus run(final IProgressMonitor p_Monitor)
	{
		Double a1, b1, a2, b2;
		Double actualX, actualY;

		p_Monitor.beginTask("Calculating...", IProgressMonitor.UNKNOWN);
		for (Integer x = 0; x < m_Size.x; x++)
		{
			final Integer tX = x - m_HalfSize.x;
			for (Integer y = 0; y < m_Size.y; y++)
			{
				final Integer tY = y - m_HalfSize.y;
				actualX = m_CenterX + tX.doubleValue() * m_ZoomFactor;
				actualY = m_CenterY + tY.doubleValue() * m_ZoomFactor;

				a1 = actualX;
				b1 = actualY;
				m_ConvergenceCheck = 0;
				do
				{
					m_ConvergenceCheck++;
					a2 = a1 * a1 - b1 * b1 + actualX;
					b2 = 2 * a1 * b1 + actualY;
					a1 = a2;
					b1 = b2;
				}
				while (m_ConvergenceCheck <= m_ConvergenceMax
						&& a1 * a1 + b1 * b1 < m_DivergenceCheck);

				if (m_ConvergenceCheck > 255)
				{
					m_ConvergenceCheck = 0;
				}

				m_Iterations[x][y] = m_ConvergenceCheck.intValue();

				// Color c = m_Colors.get(m_ConvergenceCheck % m_Colors.size());
				// m_OutBuffer[x][y] = ((0xFF & c.getRed()) << 16)
				// | ((0xFF & c.getGreen()) << 8)
				// | ((0xFF & c.getBlue()) << 0);
				m_OutBuffer[x][y] = colormap[m_ConvergenceCheck*m_ConvergenceCheck
						% colormap.length];
			}

		}

		return Status.OK_STATUS;
	}
}
