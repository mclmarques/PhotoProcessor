-- Example MVP Lua script for Thunder engine
function process()
    -- Apply Gaussian Blur (kernel sizes must be odd integers: 3, 5, 7, 9, 15, ...)
    GAUSSIAN_BLUR({ksizeX=15, ksizeY=15})
    
    -- Adjust brightness and contrast
    CONVERT_SCALE_ABS({alpha=1.2, beta=10})
end
