package fractal.plugin;

import org.eclipse.core.runtime.jobs.IJobChangeEvent;
import org.eclipse.core.runtime.jobs.IJobChangeListener;
import org.eclipse.core.runtime.jobs.Job;
import org.eclipse.core.runtime.jobs.JobChangeAdapter;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.DisposeEvent;
import org.eclipse.swt.events.DisposeListener;
import org.eclipse.swt.events.MouseAdapter;
import org.eclipse.swt.events.MouseEvent;
import org.eclipse.swt.events.PaintEvent;
import org.eclipse.swt.events.PaintListener;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.PaletteData;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.ui.part.ViewPart;

import fractal.util.MandelbrotJob;

public class View extends ViewPart
{

	public static final String	ID	= "fractal.plugin.view";

	protected Canvas			m_Canvas;

	/**
	 * The last finished drawing. The paint listener draws it.
	 */
	protected Image				m_Image;

	public View()
	{
		m_Zoom = 0.005;
		m_ZoomInc = m_Zoom;
	}

	/**
	 * This is a callback that will allow us to create the viewer and initialize
	 * it.
	 */
	@Override
	public void createPartControl(final Composite p_Parent)
	{
		p_Parent.setLayout(new GridLayout(1, false));
		m_Canvas = new Canvas(p_Parent, SWT.NONE);
		m_Canvas.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 1,
				1));
		m_Canvas.addListener(SWT.Resize, new Listener()
		{

			@Override
			public void handleEvent(Event event)
			{
				calculateAndDraw();
			}
		});
		m_Canvas.addPaintListener(new PaintListener()
		{
			@Override
			public void paintControl(PaintEvent e)
			{
				if (m_Image != null && !m_Image.isDisposed())
				{
					e.gc.drawImage(m_Image, 0, 0);
				}
			}
		});
		m_Canvas.addMouseListener(new MouseAdapter()
		{

			@Override
			public void mouseDown(MouseEvent e)
			{
				if (m_Zoom <= m_ZoomInc)
					m_ZoomInc = m_Zoom * 0.1;
				m_Zoom -= m_ZoomInc;

				System.out.println(m_Zoom + " " + m_ZoomInc);
				calculateAndDraw();
			}
		});
		m_Canvas.addDisposeListener(new DisposeListener()
		{
			@Override
			public void widgetDisposed(DisposeEvent e)
			{
				if (m_MandlebrotJob != null)
				{
					m_MandlebrotJob.cancel();
				}
				if (m_Image != null)
				{
					m_Image.dispose();
				}
			}
		});
	}

	protected Double	m_ZoomInc;
	protected Double	m_Zoom;

	protected void calculateAndDraw()
	{
		final Point size = getBufferSize();
		if (size.x <= 0 || size.y <= 0)
		{
			return;
		}
		if (m_MandlebrotJob != null)
		{
			m_MandlebrotJob.cancel();
		}
		// Each job gets its own buffer, so that a job that finishes late does
		// not read the buffer of a newer job.
		final Integer[][] buffer = new Integer[size.x][size.y];
		final Job[] job = new Job[1];
		job[0] = new MandelbrotJob("", buffer, size, -1.5, 0.0, m_Zoom,
				createUpdateListener(job, buffer, size));
		m_MandlebrotJob = job[0];
		m_MandlebrotJob.schedule();
	}

	/**
	 * When the job is done, make an image from its buffer and repaint the
	 * canvas. The result of a job that a newer job replaced is ignored.
	 */
	protected IJobChangeListener createUpdateListener(final Job[] p_Job,
			final Integer[][] p_Buffer, final Point p_Size)
	{
		return new JobChangeAdapter()
		{
			@Override
			public void done(final IJobChangeEvent event)
			{
				if (m_Canvas == null || m_Canvas.isDisposed())
				{
					return;
				}
				m_Canvas.getDisplay().asyncExec(new Runnable()
				{
					@Override
					public void run()
					{
						if (m_Canvas.isDisposed() || p_Job[0] != m_MandlebrotJob)
						{
							return;
						}
						final ImageData id = new ImageData(p_Size.x, p_Size.y,
								24, new PaletteData(0xFF0000, 0x00FF00, 0x0000FF));
						for (int x = 0; x < p_Size.x; x++)
						{
							for (int y = 0; y < p_Size.y; y++)
							{
								id.setPixel(x, y, p_Buffer[x][y]);
							}
						}
						if (m_Image != null)
						{
							m_Image.dispose();
						}
						m_Image = new Image(m_Canvas.getDisplay(), id);
						m_Canvas.redraw();
					}
				});
			}
		};
	}

	protected Job	m_MandlebrotJob	= null;

	protected Point getBufferSize()
	{
		if (m_Canvas == null)
		{
			return new Point(0, 0);
		}
		else
		{
			return m_Canvas.getSize();
		}
	}

	/**
	 * Passing the focus request to the viewer's control.
	 */
	@Override
	public void setFocus()
	{
		m_Canvas.setFocus();
	}
}
